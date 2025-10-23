import json


def parse_hts_json(json_file_path, callback):
    with open(json_file_path, "r", encoding="utf-8") as file:
        data = json.load(file)

        lines = []
        for item in data:
            if item.get("indent") != "0":
                continue

            htsno = item.get("htsno", "").strip()
            description = item.get("description", "").strip()

            if htsno:
                lines.append(callback(htsno, description))

    return lines


def get_line(htsno, desc):
    escaped_desc = desc.replace("'", "''")
    return f"INSERT INTO hs_heading (hs_cat_code, hs_head_code, description) VALUES ('{htsno[0:2]}', '{htsno[2:4]}', '{escaped_desc}');"


if __name__ == "__main__":
    json_file_path = "htsdata.json"

    hts_entries = parse_hts_json(json_file_path, get_line)

    print(f"Found {len(hts_entries)} unique top-level HTS entries")
    
    with open("htsdata.json.sql", "w", encoding="utf-8") as f:
        f.write("\n".join(hts_entries))
