import csv
import re

csv_file = (
    "/Users/kai/Code/Y3S1/csd/proj/CSD_Tariffic/data/SGAllHSCode20251023165726.csv"
)
output_file = "/Users/kai/Code/Y3S1/csd/proj/CSD_Tariffic/data/sgallhscode.sql"

hs6_entries = {}

with open(csv_file, "r", newline="", encoding="utf-8") as f:
    reader = csv.reader(f)
    header = next(reader)
    for row in reader:
        if len(row) < 4:
            continue

        hs_code = row[1].strip()
        description = row[2].strip()
        uom = row[3].strip()

        hs6 = hs_code[:6]

        if hs6 not in hs6_entries:
            cleaned_description = re.sub(r"\s*\([A-Z]+\)\s*$", "", description)
            escaped_description = cleaned_description.replace("'", "''")
            escaped_uom = uom.replace("'", "''")

            hs_cat_code = hs_code[0:2]
            hs_head_code = hs_code[2:4]
            hs_sub_code = hs_code[4:6]

            hs6_entries[hs6] = {
                "hs_code": hs6,
                "hs_cat_code": hs_cat_code,
                "hs_head_code": hs_head_code,
                "hs_sub_code": hs_sub_code,
                "description": escaped_description,
                "uom": escaped_uom,
            }

with open(output_file, "w", encoding="utf-8") as f:
    for hs6, entry in hs6_entries.items():
        sql = (
            f"INSERT INTO hs_codes (hs_code, hs_cat_code, hs_head_code, hs_sub_code, description, uom) "
            f"VALUES ('{entry['hs_code']}', '{entry['hs_cat_code']}', '{entry['hs_head_code']}', "
            f"'{entry['hs_sub_code']}', '{entry['description']}', '{entry['uom']}');\n"
        )
        f.write(sql)

print(f"Generated {len(hs6_entries)} SQL INSERT statements")
print(f"Output written to {output_file}")
