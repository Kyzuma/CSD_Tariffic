/* src/utils/excelExport.js */
export function exportTariffExcel(input, options = {}) {
  if (typeof window === "undefined" || !window.XLSX) {
    throw new Error("window.XLSX is required");
  }
  const XLSX = window.XLSX;

  // Normalize to rows (AOA). Never mutate caller input.
  const rows = Array.isArray(input)
    ? input.map((r) => (Array.isArray(r) ? [...r] : r))
    : Array.isArray(input?.rows)
      ? input.rows.map((r) => (Array.isArray(r) ? [...r] : r))
      : [];

  // Merge object payloads + explicit options for metadata fields.
  const obj = Array.isArray(input)
    ? { ...options }
    : { ...(input || {}), ...options };

  const description = obj.description ?? obj.desc ?? null;
  const amount = obj.tariffAmount ?? null;
  const finalTotal = obj.total ?? null;
  const currencySymbol = obj.currencySymbol ?? "";
  const sheetName = obj.sheetName ?? "Trade Term Report";
  const filename = obj.filename ?? `trade-term-report-${Date.now()}.xlsx`;

  if (description) rows.push(["Tariff Description:", description]);
  if (typeof amount === "number") rows.push(["Tariff Amount:", amount]);
  if (typeof finalTotal === "number")
    rows.push([], ["FINAL TOTAL:", finalTotal]);

  const wb = XLSX.utils.book_new();
  const ws = XLSX.utils.aoa_to_sheet(rows);

  // Column widths
  ws["!cols"] = [{ wch: 30 }, { wch: 50 }];

  // Merge title row across A:B if first row is a single cell (your report title)
  if (rows[0] && rows[0].length === 1) {
    ws["!merges"] = [{ s: { r: 0, c: 0 }, e: { r: 0, c: 1 } }];
  }

  // Locate the "FINAL TOTAL:" row (if present)
  let finalTotalRow = -1;
  for (let i = 0; i < rows.length; i++) {
    if (rows[i] && rows[i][0] === "FINAL TOTAL:") {
      finalTotalRow = i;
      break;
    }
  }

  const range = XLSX.utils.decode_range(ws["!ref"]);
  const currencyFmt = currencySymbol ? `${currencySymbol}#,##0.00` : "#,##0.00";

  for (let R = range.s.r; R <= range.e.r; ++R) {
    for (let C = range.s.c; C <= range.e.c; ++C) {
      const addr = XLSX.utils.encode_cell({ r: R, c: C });
      const cell = ws[addr];
      if (!cell) continue;

      // Title style (A1)
      if (R === 0 && C === 0) {
        cell.s = {
          font: { bold: true, sz: 16, color: { rgb: "1E293B" } },
          fill: { fgColor: { rgb: "E2E8F0" } },
          alignment: { horizontal: "center", vertical: "center" },
        };
      }

      // Section heading heuristic: Col A is ALL CAPS and not row 0
      if (
        C === 0 &&
        typeof cell.v === "string" &&
        cell.v === cell.v.toUpperCase() &&
        R !== 0
      ) {
        cell.s = {
          font: { bold: true, sz: 12, color: { rgb: "1E293B" } },
          fill: { fgColor: { rgb: "F1F5F9" } },
          alignment: { horizontal: "left", vertical: "center" },
        };
      }

      // "FINAL TOTAL:" label style
      if (cell.v === "FINAL TOTAL:") {
        cell.s = {
          font: { bold: true, sz: 14, color: { rgb: "FFFFFF" } },
          fill: { fgColor: { rgb: "0F172A" } },
        };
      }

      // Style FINAL TOTAL amount
      if (R === finalTotalRow && C === 1) {
        cell.s = {
          font: { bold: true, sz: 14, color: { rgb: "FFFFFF" } },
          fill: { fgColor: { rgb: "0F172A" } },
          numFmt: currencyFmt,
          alignment: { horizontal: "right" },
        };
      }

      // Default: any numeric values in column B get currency format
      if (C === 1 && typeof cell.v === "number") {
        cell.s = Object.assign({}, cell.s, {
          numFmt: currencyFmt,
          alignment: { horizontal: "right" },
        });
      }
    }
  }

  XLSX.utils.book_append_sheet(wb, ws, sheetName);
  XLSX.writeFile(wb, filename, { cellStyles: true });
}
