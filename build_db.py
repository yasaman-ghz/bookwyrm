"""Build the pre-populated Room database (app/src/main/assets/points.db).

Usage:
    py build_db.py <data.xlsx|data.csv> <room-schema.json> <output.db>

Example (from the project root):
    py build_db.py "../Points of Interest.xlsx" app/schemas/com.example.bookwyrm.data.AppDatabase/1.json app/src/main/assets/points.db

The tables are created from Room's exported schema JSON, so the result always
matches what Room validates on first launch. Regenerate the schema first with
    gradlew :app:kspDebugKotlin
whenever the Point entity changes (and bump the @Database version).

Reading .xlsx needs openpyxl:  py -m pip install openpyxl
Reading .csv needs nothing extra.
"""

import csv
import json
import os
import re
import sqlite3
import sys


def normalize(name):
    """'Postal Code' / 'postal_code' / 'postalCode' -> 'postalcode'."""
    return re.sub(r"[^a-z0-9]", "", str(name or "").lower())


def read_rows(path):
    """Return (headers, rows) from the first sheet of an .xlsx or from a .csv."""
    ext = os.path.splitext(path)[1].lower()
    if ext in (".xlsx", ".xlsm"):
        try:
            import openpyxl
        except ImportError:
            sys.exit("Reading .xlsx needs openpyxl. Install it with:  py -m pip install openpyxl")
        wb = openpyxl.load_workbook(path, read_only=True, data_only=True)
        sheet = wb.worksheets[0]
        rows = [list(r) for r in sheet.iter_rows(values_only=True)]
        wb.close()
    elif ext == ".csv":
        with open(path, newline="", encoding="utf-8-sig") as f:
            rows = list(csv.reader(f))
    else:
        sys.exit(f"Unsupported data file type: {ext} (use .xlsx or .csv)")

    # Drop fully empty rows (common at the bottom of spreadsheets).
    rows = [r for r in rows if any(c not in (None, "") for c in r)]
    if not rows:
        sys.exit(f"No data found in {path}")
    return rows[0], rows[1:]


def convert(value, affinity, not_null, column, row_num):
    if isinstance(value, str):
        value = value.strip()
    if value is None or value == "":
        if not_null:
            sys.exit(f"Row {row_num}: column '{column}' is empty but the entity requires a value.")
        return None
    try:
        if affinity == "INTEGER":
            return int(float(value))
        if affinity == "REAL":
            return float(value)
    except ValueError:
        sys.exit(f"Row {row_num}: column '{column}' should be a number, got {value!r}.")
    return str(value)


def main():
    if len(sys.argv) != 4:
        sys.exit(__doc__)
    data_path, schema_path, out_path = sys.argv[1:]

    with open(schema_path, encoding="utf-8") as f:
        db = json.load(f)["database"]
    version = db["version"]

    entities = db["entities"]
    if len(entities) != 1:
        sys.exit("This script expects exactly one entity (Point) in the schema.")
    entity = entities[0]
    table = entity["tableName"]
    fields = entity["fields"]
    pk_cols = entity["primaryKey"]["columnNames"]
    auto_pk = entity["primaryKey"].get("autoGenerate", False)

    headers, rows = read_rows(data_path)
    header_index = {normalize(h): i for i, h in enumerate(headers)}

    # Match spreadsheet columns to entity columns by name.
    columns = []  # (columnName, affinity, notNull, sheet index)
    missing = []
    for fld in fields:
        col = fld["columnName"]
        idx = header_index.get(normalize(col))
        if idx is None:
            idx = header_index.get(normalize(fld["fieldPath"]))
        if idx is None:
            if col in pk_cols and auto_pk:
                continue  # let SQLite assign ids
            if not fld.get("notNull", False):
                continue  # optional column, leave NULL
            missing.append(col)
            continue
        columns.append((col, fld["affinity"], fld.get("notNull", False), idx))
    if missing:
        sys.exit(f"Data file is missing required columns: {', '.join(missing)}\n"
                 f"Found headers: {headers}")

    os.makedirs(os.path.dirname(os.path.abspath(out_path)), exist_ok=True)
    tmp_path = out_path + ".tmp"
    if os.path.exists(tmp_path):
        os.remove(tmp_path)

    conn = sqlite3.connect(tmp_path)
    try:
        conn.execute(entity["createSql"].replace("${TABLE_NAME}", table))
        for index in entity.get("indices", []):
            conn.execute(index["createSql"].replace("${TABLE_NAME}", table))
        for query in db.get("setupQueries", []):
            conn.execute(query)

        names = [c[0] for c in columns]
        sql = (f"INSERT INTO `{table}` ({', '.join(f'`{n}`' for n in names)}) "
               f"VALUES ({', '.join('?' for _ in names)})")
        count = 0
        for row_num, row in enumerate(rows, start=2):
            values = [
                convert(row[idx] if idx < len(row) else None, affinity, not_null, col, row_num)
                for col, affinity, not_null, idx in columns
            ]
            conn.execute(sql, values)
            count += 1

        # Room checks user_version against @Database(version = ...) when copying the asset.
        conn.execute(f"PRAGMA user_version = {int(version)}")
        conn.commit()
    finally:
        conn.close()

    os.replace(tmp_path, out_path)
    print(f"Wrote {count} rows to {out_path} (table '{table}', schema version {version}).")


if __name__ == "__main__":
    main()
