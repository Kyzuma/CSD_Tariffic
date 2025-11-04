// src/utils/globeRenderer.js
import * as d3 from "d3";
import * as topojson from "topojson-client";

/**
 * Render an orthographic globe with optional source/destination highlight and arc.
 * Works with plain values OR Vue refs (auto-unwraps).
 *
 * @param {Object} cfg
 * @param {HTMLElement|Ref} cfg.globeSvg           - <svg> element or Vue ref to it
 * @param {Object|Ref}       cfg.worldData         - TopoJSON world data (e.g., countries-110m.json)
 * @param {Object|Ref}       cfg.isoToIdMapping    - { "SG": 702, "US": 840, ... } mapping to topo country IDs
 * @param {Object|Ref}       cfg.form              - { from: "SG Singapore", to: "US United States", ... }
 * @param {number}           [cfg.width=400]
 * @param {number}           [cfg.height=400]
 * @param {number}           [cfg.sensitivity=5]
 *
 * @returns {Object} { destroy() } // call to remove listeners/timers
 */
export function renderGlobeLib({
  globeSvg,
  worldData,
  isoToIdMapping,
  form,
  width = 400,
  height = 400,
  sensitivity = 5,
} = {}) {
  // --- helpers ---------------------------------------------------------------
  const unwrap = (v) =>
    v && typeof v === "object" && "value" in v ? v.value : v;
  const svgEl = unwrap(globeSvg);
  const topo = unwrap(worldData);
  const isoMap = unwrap(isoToIdMapping);
  const theForm = unwrap(form) || {};

  if (!svgEl || !topo) return { destroy() {} };

  const sourceIso = theForm.from?.isocode;
  const destIso = theForm.to?.isocode;

  // bail if mapping isn't ready
  if (!isoMap || !Object.keys(isoMap).length) {
    // console.log('[globeRenderer] ISO mapping not ready yet');
    return { destroy() {} };
  }

  // --- bootstrap -------------------------------------------------------------
  const svg = d3.select(svgEl);
  svg.selectAll("*").remove();

  const countries = topojson.feature(topo, topo.objects.countries);

  // Compute initial rotation (center between source & destination if both given)
  let initialRotation = [0, -30];

  const findFeatureByIso = (iso) =>
    countries.features.find((f) => f.id === isoMap[iso]);

  if (sourceIso && destIso && isoMap[sourceIso] && isoMap[destIso]) {
    const src = findFeatureByIso(sourceIso);
    const dst = findFeatureByIso(destIso);
    if (src && dst) {
      const srcC = d3.geoCentroid(src);
      const dstC = d3.geoCentroid(dst);
      const midLon = (srcC[0] + dstC[0]) / 2;
      const midLat = (srcC[1] + dstC[1]) / 2;
      initialRotation = [-midLon, -midLat];
    }
  } else if (sourceIso && isoMap[sourceIso]) {
    const src = findFeatureByIso(sourceIso);
    if (src) {
      const c = d3.geoCentroid(src);
      initialRotation = [-c[0], -c[1]];
    }
  }

  const projection = d3
    .geoOrthographic()
    .scale(180)
    .center([0, 0])
    .rotate(initialRotation)
    .translate([width / 2, height / 2]);

  const path = d3.geoPath().projection(projection);
  const initialScale = projection.scale();

  // SVG size (optional if set via CSS)
  svg.attr("viewBox", `0 0 ${width} ${height}`);

  // Globe background
  svg
    .append("circle")
    .attr("cx", width / 2)
    .attr("cy", height / 2)
    .attr("r", initialScale)
    .attr("fill", "#e0f2fe")
    .attr("stroke", "#0284c7")
    .attr("stroke-width", 1.5);

  // Graticule
  const graticuleGenerator = d3.geoGraticule();
  const graticulePath = svg
    .append("path")
    .datum(graticuleGenerator)
    .attr("class", "graticule")
    .attr("d", path)
    .attr("fill", "none")
    .attr("stroke", "#cbd5e1")
    .attr("stroke-width", 0.5);

  // Countries
  const countryGroup = svg.append("g").attr("class", "countries");
  const countryPaths = countryGroup
    .selectAll("path")
    .data(countries.features)
    .enter()
    .append("path")
    .attr("d", path)
    .attr("fill", (d) => {
      const id = d.id;
      if (sourceIso && isoMap[sourceIso] === id) return "#10b981"; // source = green
      if (destIso && isoMap[destIso] === id) return "#3b82f6"; // dest   = blue
      return "#f1f5f9";
    })
    .attr("stroke", "#94a3b8")
    .attr("stroke-width", 0.5)
    .style("opacity", (d) => {
      const id = d.id;
      if (sourceIso && isoMap[sourceIso] === id) return 1;
      if (destIso && isoMap[destIso] === id) return 1;
      return 0.7;
    });

  // Arc (trade route)
  let arcPath = null;
  if (sourceIso && destIso && isoMap[sourceIso] && isoMap[destIso]) {
    const src = findFeatureByIso(sourceIso);
    const dst = findFeatureByIso(destIso);

    if (src && dst) {
      const srcC = d3.geoCentroid(src);
      const dstC = d3.geoCentroid(dst);

      const interpolate = d3.geoInterpolate(srcC, dstC);
      const coords = [];
      for (let i = 0; i <= 100; i++) coords.push(interpolate(i / 100));

      const arcLine = { type: "LineString", coordinates: coords };

      arcPath = svg
        .append("path")
        .datum(arcLine)
        .attr("class", "trade-route")
        .attr("d", path)
        .attr("fill", "none")
        .attr("stroke", "#f59e0b")
        .attr("stroke-width", 3)
        .attr("stroke-dasharray", "8,4")
        .attr("stroke-linecap", "round")
        .style("opacity", 0.9);
    }
  }

  // Rotation state + updates
  let currentRotation = [...initialRotation];
  let rotationTimer = null;

  const updatePaths = () => {
    projection.rotate(currentRotation);
    graticulePath.attr("d", path);
    countryPaths.attr("d", path);
    if (arcPath) arcPath.attr("d", path);
  };

  // Auto-rotate only if no countries selected
  const shouldAutoRotate = false;
  if (!sourceIso && !destIso && shouldAutoRotate) {
    const rotationStep = 0.6; // degrees per tick (~35deg/sec at 60fps)
    rotationTimer = d3.interval(() => {
      currentRotation[0] = (currentRotation[0] + rotationStep) % 360;
      currentRotation[1] = -30;
      updatePaths();
    }, 60);
  }

  // Drag behavior
  const dragBehavior = d3
    .drag()
    .on("start", () => {
      if (rotationTimer) {
        rotationTimer.stop();
        rotationTimer = null;
      }
    })
    .on("drag", (event) => {
      currentRotation[0] += event.dx / sensitivity;
      currentRotation[1] -= event.dy / sensitivity;
      currentRotation[1] = Math.max(-90, Math.min(90, currentRotation[1]));
      updatePaths();
    });

  svg.call(dragBehavior);

  // Cleanup
  function destroy() {
    try {
      if (rotationTimer) rotationTimer.stop();
      svg.on(".drag", null); // remove drag listeners
      svg.selectAll("*").remove();
    } catch (e) {
      // no-op
    }
  }

  return { destroy };
}
