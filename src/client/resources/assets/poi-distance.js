(() => {
    "use strict";
    const get = id => document.getElementById(id);
    const panel = get("poi-distance-panel");
    const open = get("btn-poi-distance");
    const close = get("poi-distance-close");
    const calc = get("poi-distance-calculate");
    const start = get("poi-distance-start");
    const end = get("poi-distance-end");
    const result = get("poi-distance-result");
    if (![panel, open, close, calc, start, end, result].every(Boolean)) return;
    function toggle(visible) {
        panel.hidden = !visible;
        open.setAttribute("aria-expanded", String(visible));
        if (visible) start.focus();
        else open.focus();
    }
    open.addEventListener("click", () => toggle(panel.hidden));
    close.addEventListener("click", () => toggle(false));
    [start, end].forEach(el => el.addEventListener("change", () => {result.hidden = true;}));
    function haversine(lat1, lon1, lat2, lon2) {
        const rad = x => x * Math.PI / 180;
        const a = Math.sin(rad(lat2-lat1)/2)**2 +
            Math.cos(rad(lat1))*Math.cos(rad(lat2))*Math.sin(rad(lon2-lon1)/2)**2;
        return 6371000 * 2 * Math.asin(Math.sqrt(Math.max(0, Math.min(1,a))));
    }
    function show(message, error=false) {
        result.textContent = message;
        result.classList.toggle("distance-error",error);
        result.hidden = false;
    }
    function coords(option) {
        const lat = option.dataset.lat, lon = option.dataset.lon;
        if (!lat || !lon || !lat.trim() || !lon.trim()) return null;
        const x = Number(lat), y = Number(lon);
        return Number.isFinite(x) && Number.isFinite(y) && Math.abs(x)<=90 && Math.abs(y)<=180 ? [x,y] : null;
    }
    calc.addEventListener("click", () => {
        if (!start.value || !end.value) return show("Vui lòng chọn đầy đủ hai POI.",true);
        if (start.value === end.value) return show("Vui lòng chọn hai POI khác nhau.",true);
        const p = start.selectedOptions[0], q = end.selectedOptions[0];
        const a = coords(p), b = coords(q);
        if (!a || !b) return show("Tọa độ POI không hợp lệ.",true);
        const d = haversine(...a,...b);
        const formatted = new Intl.NumberFormat("vi-VN",{maximumFractionDigits:2,minimumFractionDigits:2}).format(d>=1000?d/1000:d);
        show(`${p.textContent} → ${q.textContent} | Khoảng cách: ${formatted} ${d>=1000?"km":"m"} (đường chim bay)`);
    });
})();
