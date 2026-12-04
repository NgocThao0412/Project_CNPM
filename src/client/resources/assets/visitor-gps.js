/* Saigon Audio Guide - real GPS for the existing Client map, not a simulator.
 * The visitor's coordinates never leave this browser. No backend/API calls.
 */
(function () {
  'use strict';

  function init() {
    const $ = (id) => document.getElementById(id);
    const startButton = $('sgu-gps-start');
    const stopButton = $('sgu-gps-stop');
    const centerButton = $('sgu-gps-center');
    const status = $('sgu-gps-status');
    const coordinates = $('sgu-gps-coordinates');
    const nearestBox = $('sgu-gps-nearest');
    const nearestText = $('sgu-gps-nearest-text');
    const nearestLink = $('sgu-gps-nearest-link');
    const pointsBox = $('sgu-gps-pois');
    const diagram = $('sgu-coordinate-diagram');
    const diagramLayer = $('sgu-gps-layer');
    if (!startButton || !stopButton || !centerButton || !status || !pointsBox) return;

    const language = (document.documentElement.lang || 'vi').toLowerCase().slice(0, 2);
    const messages = {
      vi: {
        starting: 'Đang xin quyền và tìm tín hiệu GPS…',
        active: 'GPS thực tế đang cập nhật vị trí.',
        stopped: 'Đã dừng GPS. Vị trí không được lưu lên máy chủ.',
        unsupported: 'Trình duyệt này không hỗ trợ GPS.',
        https: 'GPS trên điện thoại cần HTTPS. Hãy mở trang bằng liên kết HTTPS (hoặc localhost khi thử trên máy tính).',
        denied: 'Bạn đã từ chối quyền vị trí. Hãy bật quyền Vị trí cho website trong cài đặt trình duyệt rồi thử lại.',
        unavailable: 'Chưa lấy được vị trí. Hãy bật định vị trên điện thoại, ra nơi thoáng và thử lại.',
        timeout: 'GPS phản hồi chậm. Đang tiếp tục chờ vị trí…',
        invalid: 'Trình duyệt trả về tọa độ không hợp lệ.',
        outside: 'Vị trí thật đang nằm ngoài phạm vi sơ đồ POI. Có thể chuyển sang bản đồ nền để xem.',
        coords: 'Vị trí thật', accuracy: 'Độ chính xác ước tính',
        nearby: 'POI gần nhất', within: 'Bạn đang trong bán kính kích hoạt',
        notWithin: 'Chưa vào bán kính kích hoạt POI',
        uncertainty: 'Tín hiệu GPS chưa đủ chính xác để xác nhận điểm dừng.',
        meters: 'm', km: 'km'
      },
      en: {
        starting: 'Requesting location permission and GPS fix…', active: 'Live GPS is updating your location.',
        stopped: 'GPS stopped. Your location is not saved to the server.',
        unsupported: 'This browser does not support location services.',
        https: 'Live GPS requires HTTPS on phones. Use an HTTPS address (or localhost on your computer).',
        denied: 'Location access was denied. Enable it in your browser settings and retry.',
        unavailable: 'Location unavailable. Turn on GPS, move outdoors, and retry.',
        timeout: 'GPS is taking longer than expected. Still waiting for a fix…',
        invalid: 'The browser supplied invalid coordinates.',
        outside: 'Your position is outside this coordinate diagram. Try the online map.',
        coords: 'Live position', accuracy: 'Estimated accuracy',
        nearby: 'Nearest POI', within: 'Within activation radius',
        notWithin: 'Outside the POI activation radius',
        uncertainty: 'GPS accuracy is too low to confirm this stop.', meters: 'm', km: 'km'
      },
      zh: {
        starting: '正在请求定位权限和 GPS 信号…', active: '实时 GPS 正在更新位置。',
        stopped: '已停止 GPS，位置不会上传到服务器。', unsupported: '此浏览器不支持定位。',
        https: '手机实时定位需要 HTTPS，请使用 HTTPS 地址访问。',
        denied: '定位权限已拒绝，请在浏览器设置中开启后重试。',
        unavailable: '无法获取位置，请开启手机定位并到开阔处重试。',
        timeout: 'GPS 响应较慢，正在继续等待…', invalid: '浏览器返回了无效坐标。',
        outside: '当前位置超出坐标图范围，请切换到在线地图。',
        coords: '实时位置', accuracy: '估计精度', nearby: '最近地点',
        within: '位于触发范围内', notWithin: '尚未进入触发范围',
        uncertainty: 'GPS 精度不足以确认已到达。', meters: '米', km: '公里'
      },
      ko: {
        starting: '위치 권한과 GPS 신호를 확인하는 중…', active: '실시간 GPS 위치를 업데이트하고 있습니다.',
        stopped: 'GPS가 중지되었습니다. 위치는 서버에 저장되지 않습니다.',
        unsupported: '이 브라우저는 위치 서비스를 지원하지 않습니다.',
        https: '휴대전화 GPS는 HTTPS 주소에서만 사용할 수 있습니다.',
        denied: '위치 권한이 거부되었습니다. 브라우저 설정에서 허용 후 다시 시도하세요.',
        unavailable: '위치를 가져올 수 없습니다. 위치 서비스를 켜고 야외에서 다시 시도하세요.',
        timeout: 'GPS 응답이 느립니다. 계속 위치를 기다리는 중…',
        invalid: '브라우저가 올바르지 않은 좌표를 반환했습니다.',
        outside: '현재 위치가 좌표 지도 범위 밖에 있습니다. 온라인 지도를 이용하세요.',
        coords: '현재 위치', accuracy: '예상 정확도', nearby: '가장 가까운 장소',
        within: '활성화 반경 안에 있습니다', notWithin: '활성화 반경 밖에 있습니다',
        uncertainty: 'GPS 정확도가 낮아 도착 여부를 확인할 수 없습니다.', meters: 'm', km: 'km'
      }
    };
    const t = messages[language] || messages.vi;

    const points = Array.from(pointsBox.querySelectorAll('.sgu-gps-poi'))
      .map((element) => ({
        id: element.dataset.id, name: element.dataset.name,
        lat: Number(element.dataset.lat), lon: Number(element.dataset.lon),
        radius: Number(element.dataset.radius)
      })).filter((point) => Number.isFinite(point.lat) && Number.isFinite(point.lon));

    let watchId = null;
    let active = false;
    let generation = 0;
    let latest = null;
    let map = window.sguPoiMap || null;
    let marker = null;
    let markerRing = null;
    let latestMapFix = null;
    let firstFix = true;
    let simulatedPosition = null;
    let selectedRange = null;
    let customMarker = null;
    let mapClickRegistered = false;
    let placingRangePoint = false;
    let rangeNeedsFit = false;
    let diagramRange = null;
    const diagramViewBox = diagram && diagram.getAttribute('viewBox');
    const rangeSelect = $('sgu-range-select');
    const rangeAdd = $('sgu-range-add');
    const rangeClear = $('sgu-range-clear');
    const rangeStatus = $('sgu-range-status');
    const rangeResult = $('sgu-poi-radius-result');
    const rangeRadiusInput = $('sgu-range-radius');
    const rangeSourceId = 'sgu-selected-poi-range';
    const rangeFillId = 'sgu-selected-poi-range-fill';
    const rangeOutlineId = 'sgu-selected-poi-range-outline';
    const autoStatus = $('sgu-auto-audio-status');
    const autoPlayer = $('sgu-auto-audio-player');

    const playedPois = new Set();
    const loadingPois = new Set();

    function setStatus(text, state) {
      status.textContent = text;
      status.dataset.state = state || 'normal';
    }
    function formatDistance(meters) {
      return meters < 1000 ? Math.round(meters) + ' ' + t.meters
        : (meters / 1000).toFixed(2) + ' ' + t.km;
    }

    function getRangeMeters() {
      const raw = Number(rangeRadiusInput && rangeRadiusInput.value);
      if (!Number.isFinite(raw)) return 1000;
      return Math.max(100, Math.min(5000, Math.round(raw / 100) * 100));
    }

    function formatRangeLabel(meters) {
      if (meters >= 1000 && meters % 1000 === 0) {
        return (meters / 1000) + ' km';
      }
      return meters + ' m';
    }

    function haversine(lat, lon, otherLat, otherLon) {
      const radians = (deg) => deg * Math.PI / 180;
      const dLat = radians(otherLat - lat);
      const dLon = radians(otherLon - lon);
      const a = Math.min(1, Math.max(0, Math.sin(dLat / 2) ** 2
        + Math.cos(radians(lat)) * Math.cos(radians(otherLat)) * Math.sin(dLon / 2) ** 2));
      return 6371000 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    function circlePolygon(lat, lon, radiusMeters, points = 128) {
      const coordinates = [];
      const earthRadius = 6371000;
      for (let i = 0; i < points; i++) {
        const bearing = i * 360 / points * Math.PI / 180;
        const angularDistance = radiusMeters / earthRadius;
        const lat1 = lat * Math.PI / 180;
        const lon1 = lon * Math.PI / 180;
        const lat2 = Math.asin(
          Math.sin(lat1) * Math.cos(angularDistance) +
          Math.cos(lat1) * Math.sin(angularDistance) * Math.cos(bearing)
        );
        const lon2 = lon1 + Math.atan2(
          Math.sin(bearing) * Math.sin(angularDistance) * Math.cos(lat1),
          Math.cos(angularDistance) - Math.sin(lat1) * Math.sin(lat2)
        );
        coordinates.push([
          lon2 * 180 / Math.PI,
          lat2 * 180 / Math.PI
        ]);
      }
      coordinates.push(coordinates[0]);
      return {
        type: 'Feature',
        properties: {},
        geometry: { type: 'Polygon', coordinates: [coordinates] }
      };
    }

    function rangeRows(center, candidates = points) {
      return candidates
        .filter(point => String(point.id) !== String(center.id))
        .map(point => ({
          point,
          distance: haversine(center.lat, center.lon, point.lat, point.lon)
        }))
        .filter(row => row.distance <= getRangeMeters() + 1e-6)
        .sort((a, b) => a.distance - b.distance);
    }

    function updateRangeControls() {
      if (rangeSelect) rangeSelect.value = selectedRange && selectedRange.id !== null
        ? String(selectedRange.id) : '';
      if (rangeAdd) {
        rangeAdd.disabled = !map && !diagram;
        rangeAdd.textContent = placingRangePoint ? 'Hủy đặt điểm' : 'Thêm điểm tùy chọn';
        rangeAdd.setAttribute('aria-pressed', String(placingRangePoint));
      }
      if (rangeClear) rangeClear.disabled = !selectedRange && !placingRangePoint;
      if (rangeStatus) {
        rangeStatus.textContent = placingRangePoint
          ? 'Bấm vào vị trí trống trên bản đồ để đặt tâm tìm kiếm.'
          : selectedRange
            ? 'Tâm tìm kiếm: ' + selectedRange.name + ' · Bán kính ' + formatRangeLabel(getRangeMeters())
            : 'Chọn một POI trong danh sách hoặc trên bản đồ. Không cần bật GPS.';
      }
      if (map && typeof map.getCanvas === 'function') {
        map.getCanvas().style.cursor = placingRangePoint ? 'crosshair' : '';
      }
      if (diagram) diagram.style.cursor = placingRangePoint ? 'crosshair' : '';
    }

    function renderNearbyPoiList(center) {
      const rows = center ? rangeRows(center) : [];
      const ids = new Set(rows.map(row => String(row.point.id)));
      if (typeof document.querySelectorAll === 'function') {
        document.querySelectorAll('.sgu-poi-marker').forEach(el => {
          el.classList.toggle('range-nearby', ids.has(String(el.dataset.poiId)));
          if (center && center.id === null) el.classList.remove('selected');
        });
      }
      if (diagram) {
        diagram.querySelectorAll('a[href*="/map?id="]').forEach(link => {
          const id = new URL(link.getAttribute('href'), window.location.href).searchParams.get('id');
          const pin = link.querySelector('.map-pin');
          if (pin) {
            pin.classList.toggle('range-nearby', ids.has(id));
            if (center && center.id === null) pin.classList.remove('active');
          }
          if (center && center.id === null) {
            const halo = link.querySelector('circle[data-selection-halo="true"]');
            if (halo) halo.remove();
          }
        });
      }
      if (!rangeResult) return;
      rangeResult.replaceChildren();
      rangeResult.hidden = !center;
      if (!center) return;
      const heading = document.createElement('h4');
      heading.textContent = rows.length + ' POI khác trong bán kính ' + formatRangeLabel(getRangeMeters());
      rangeResult.appendChild(heading);
      const info = document.createElement('p');
      info.textContent = 'Khoảng cách đường chim bay từ tâm: ' + center.name;
      rangeResult.appendChild(info);
      if (!rows.length) {
        const empty = document.createElement('p');
        empty.textContent = 'Không có POI nào khác trong vòng bán kính ' + formatRangeLabel(getRangeMeters()) + '.';
        rangeResult.appendChild(empty);
        return;
      }
      const list = document.createElement('ul');
      rows.forEach(({ point, distance }) => {
        const item = document.createElement('li');
        const link = document.createElement('a');
        link.href = '/map?id=' + encodeURIComponent(point.id);
        link.textContent = point.name + ' · ' + formatDistance(distance);
        link.addEventListener('click', event => {
          if (event.button > 0 || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
          if (window.sguSelectPoi && window.sguSelectPoi(point.id)) event.preventDefault();
        });
        item.appendChild(link);
        list.appendChild(item);
      });
      rangeResult.appendChild(list);
    }

    // The radius is geographic, not a fixed number of pixels.
    function renderMapRange() {
      if (!map || typeof map.getSource !== 'function') return;
      try {
        let source = map.getSource(rangeSourceId);
        if (!selectedRange) {
          if (source) source.setData({ type: 'FeatureCollection', features: [] });
          rangeNeedsFit = false;
          return;
        }
        const feature = circlePolygon(selectedRange.lat, selectedRange.lon, getRangeMeters());
        const geoJson = { type: 'FeatureCollection', features: [feature] };
        if (!source) {
          if (typeof map.isStyleLoaded === 'function' && !map.isStyleLoaded()) return;
          map.addSource(rangeSourceId, { type: 'geojson', data: geoJson });
          source = map.getSource(rangeSourceId);
        }
        if (!map.getLayer(rangeFillId)) map.addLayer({
          id: rangeFillId, type: 'fill', source: rangeSourceId,
          paint: { 'fill-color': '#149aea', 'fill-opacity': 0.15 }
        });
        if (!map.getLayer(rangeOutlineId)) map.addLayer({
          id: rangeOutlineId, type: 'line', source: rangeSourceId,
          paint: { 'line-color': '#1267d7', 'line-width': 3, 'line-opacity': 0.95 }
        });
        source.setData(geoJson);
        if (rangeNeedsFit && typeof map.fitBounds === 'function') {
          const coords = feature.geometry.coordinates[0];
          const xs = coords.map(p => p[0]), ys = coords.map(p => p[1]);
          map.fitBounds([[Math.min(...xs), Math.min(...ys)], [Math.max(...xs), Math.max(...ys)]],
            { padding: 38, maxZoom: 16, duration: 500,
              bearing: map.getBearing(), pitch: map.getPitch() });
          rangeNeedsFit = false;
        }
      } catch (error) {
        console.warn('Không thể vẽ vòng tròn bán kính quét:', error);
      }
    }

    // The coordinate diagram also works without a MapTiler API key.
    function diagramXY(lon, lat) {
      const d = diagram.dataset;
      return [70 + (lon - Number(d.minLon)) / (Number(d.maxLon) - Number(d.minLon)) * 620,
        390 - (lat - Number(d.minLat)) / (Number(d.maxLat) - Number(d.minLat)) * 290];
    }

    function renderDiagramRange() {
      if (!diagram) return;
      if (diagramRange) { diagramRange.remove(); diagramRange = null; }
      diagram.setAttribute('viewBox', diagramViewBox);
      if (!selectedRange) return;
      const coords = circlePolygon(selectedRange.lat, selectedRange.lon, getRangeMeters())
        .geometry.coordinates[0].map(p => diagramXY(p[0], p[1]));
      const xs = coords.map(p => p[0]), ys = coords.map(p => p[1]);
      const x0 = Math.min(...xs), x1 = Math.max(...xs), y0 = Math.min(...ys), y1 = Math.max(...ys);
      const w = Math.max((x1 - x0) * 1.18, (y1 - y0) * 1.18 * 760 / 460);
      const h = w * 460 / 760;
      diagram.setAttribute('viewBox', [(x0 + x1 - w) / 2, (y0 + y1 - h) / 2, w, h].join(' '));
      const ns = 'http://www.w3.org/2000/svg';
      diagramRange = document.createElementNS(ns, 'g');
      diagramRange.setAttribute('pointer-events', 'none');
      const shape = document.createElementNS(ns, 'path');
      shape.setAttribute('d', 'M' + coords.map(p => p.join(',')).join(' L') + ' Z');
      shape.setAttribute('fill', '#149aea');
      shape.setAttribute('fill-opacity', '0.15');
      shape.setAttribute('stroke', '#1267d7');
      shape.setAttribute('stroke-width', '3');
      shape.setAttribute('vector-effect', 'non-scaling-stroke');
      diagramRange.appendChild(shape);
      // Keep a visible center even when the diagram has zoomed out.
      const xy = diagramXY(selectedRange.lon, selectedRange.lat);
      const dot = document.createElementNS(ns, 'circle');
      dot.setAttribute('cx', String(xy[0])); dot.setAttribute('cy', String(xy[1]));
      dot.setAttribute('r', String(w / 130));
      dot.setAttribute('fill', '#e63946');
      dot.setAttribute('stroke', 'white');
      dot.setAttribute('stroke-width', '2');
      dot.setAttribute('vector-effect', 'non-scaling-stroke');
      diagramRange.appendChild(dot);
      diagram.insertBefore(diagramRange, diagram.querySelector('a') || diagram.firstChild);
    }

    function removeCustomMarker() {
      if (customMarker) { customMarker.remove(); customMarker = null; }
    }
    function drawSelectedPoiRange(center) {
      selectedRange = center;
      placingRangePoint = false;
      rangeNeedsFit = !!center;
      if (!center || center.id !== null) removeCustomMarker();
      updateRangeControls();
      renderNearbyPoiList(center);
      renderDiagramRange();
      renderMapRange();
    }

    function placeRangePoint(lat, lon) {
      if (!Number.isFinite(lat) || !Number.isFinite(lon) || Math.abs(lat) > 85) return;
      lon = ((lon + 180) % 360 + 360) % 360 - 180;
      removeCustomMarker();
      const point = { id: null, lat, lon, name: 'Điểm tùy chọn (' + lat.toFixed(5) + ', ' + lon.toFixed(5) + ')' };
      if (map && window.maptilersdk && typeof window.maptilersdk.Marker === 'function') {
        const element = document.createElement('div');
        element.className = 'sgu-custom-poi-marker';
        element.textContent = '＋';
        element.title = point.name;
        customMarker = new window.maptilersdk.Marker({ element, anchor: 'center' })
          .setLngLat([lon, lat]).addTo(map);
      }
      drawSelectedPoiRange(point);
    }

    async function tryAutoNarration(point, distance, accuracy) {
      if (!autoPlayer || !point) return;

      // Chi phat khi nam trong ban kinh va GPS du chinh xac.
      if (distance > point.radius) return;

      if (!Number.isFinite(accuracy) ||
        accuracy < 0 ||
        accuracy > point.radius) {
        if (autoStatus) {
          autoStatus.textContent =
            'Đang chờ tín hiệu GPS chính xác hơn.';
        }
        return;
      }

      const key = language + ':' + point.id;

      if (playedPois.has(key) || loadingPois.has(key)) return;

      loadingPois.add(key);

      try {
        if (autoStatus) {
          autoStatus.textContent =
            'Đang tải thuyết minh: ' + point.name;
        }

        // Tim bai thuyet minh theo POI va ngon ngu.

        // Lay dung MP3 ma trang nghe thu cong dang su dung.
        const detailUrl = '/place?id=' +
          encodeURIComponent(point.id) +
          '&lang=' + encodeURIComponent(language);

        const response = await fetch(detailUrl, {
          credentials: 'same-origin',
          cache: 'no-store'
        });

        if (!response.ok) {
          throw new Error(
            'Không tải được trang thuyết minh: HTTP ' + response.status
          );
        }

        const html = await response.text();
        const detailDocument = new DOMParser()
          .parseFromString(html, 'text/html');

        const manualPlayer = detailDocument.querySelector(
          'audio[data-visitor-audio="1"]'
        );

        if (!manualPlayer) {
          throw new Error(
            'POI chưa có MP3 công khai cho ngôn ngữ đã chọn.'
          );
        }

        const audioSrc = manualPlayer.getAttribute('src');
        const audioId = manualPlayer.dataset.audioId;

        if (!audioSrc || !audioId) {
          throw new Error('Không tìm thấy nguồn MP3 hợp lệ.');
        }

        autoPlayer.pause();
        autoPlayer.dataset.audioId = audioId;
        autoPlayer.src = new URL(
          audioSrc,
          window.location.origin
        ).href;
        autoPlayer.hidden = false;

        await autoPlayer.play();
        playedPois.add(key);

        if (autoStatus) {
          autoStatus.textContent =
            'Đang thuyết minh: ' + point.name;
        }

      } catch (error) {
        console.warn('GPS auto narration:', error);

        if (autoStatus) {
          autoStatus.textContent =
            'Không thể tự phát audio: ' + error.message;
        }
      } finally {
        loadingPois.delete(key);
      }
    }

    function showClosest(lat, lon, accuracy) {
      if (!points.length || !nearestBox || !nearestText || !nearestLink) return;
      let best = null;
      for (const point of points) {
        const distance = haversine(lat, lon, point.lat, point.lon);
        if (!best || distance < best.distance) best = { point, distance };
      }
      if (!best) return;
      const { point, distance } = best;
      const inside = distance <= point.radius;
      const uncertain = inside && Number.isFinite(accuracy) && accuracy > point.radius;
      nearestText.textContent = t.nearby + ': ' + point.name + ' (' + formatDistance(distance) + '). '
        + (inside ? t.within : t.notWithin) + ' (' + formatDistance(point.radius) + ').'
        + (uncertain ? ' ' + t.uncertainty : '');
      nearestBox.hidden = false;
      nearestLink.hidden = !inside;
      if (inside) {
        nearestLink.href = '/place?id=' + encodeURIComponent(point.id);
      }
      if (inside && !uncertain) {
        void tryAutoNarration(point, distance, accuracy);
      }
    }
    function drawDiagram(lat, lon, accuracy) {
      if (!diagram || !diagramLayer) return false;
      const d = diagram.dataset;
      const minLat = Number(d.minLat), maxLat = Number(d.maxLat);
      const minLon = Number(d.minLon), maxLon = Number(d.maxLon);
      if (!(maxLat > minLat && maxLon > minLon)) return false;
      const x = 70 + (lon - minLon) / (maxLon - minLon) * 620;
      const y = 390 - (lat - minLat) / (maxLat - minLat) * 290;
      // This diagram has fixed campus bounds; do not show a false clamped GPS position.
      diagramLayer.replaceChildren();
      if (!Number.isFinite(x) || !Number.isFinite(y)
        || x < 0 || x > 760 || y < 0 || y > 460) return false;
      const ns = 'http://www.w3.org/2000/svg';
      if (Number.isFinite(accuracy) && accuracy > 0) {
        const ellipse = document.createElementNS(ns, 'ellipse');
        ellipse.setAttribute('class', 'sgu-gps-circle');
        ellipse.setAttribute('cx', String(x));
        ellipse.setAttribute('cy', String(y));
        ellipse.setAttribute('rx', String(accuracy / (111320 * Math.max(.01, Math.cos(lat * Math.PI / 180))) * 620 / (maxLon - minLon)));
        ellipse.setAttribute('ry', String(accuracy / 111320 * 290 / (maxLat - minLat)));
        diagramLayer.appendChild(ellipse);
      }
      const dot = document.createElementNS(ns, 'circle');
      dot.setAttribute('class', 'sgu-gps-position');
      dot.setAttribute('cx', String(x));
      dot.setAttribute('cy', String(y));
      dot.setAttribute('r', '8');
      diagramLayer.appendChild(dot);
      return true;
    }
    function accuracyPixels() {
      if (!map || !latestMapFix || !markerRing) return;
      const { lat, lon, accuracy } = latestMapFix;
      // MapTiler/MapLibre projects WGS84 to screen pixels at the current zoom.
      const longitudeDelta = Math.min(1, accuracy / (111320 * Math.max(.01, Math.cos(lat * Math.PI / 180))));
      const center = map.project([lon, lat]);
      const east = map.project([lon + longitudeDelta, lat]);
      const radius = Math.abs(east.x - center.x);
      if (Number.isFinite(radius)) {
        // Large circles may extend beyond the screen; the number shown is authoritative.
        markerRing.style.width = Math.max(8, radius * 2) + 'px';
        markerRing.style.height = Math.max(8, radius * 2) + 'px';
      }
    }
    function drawMap(lat, lon, accuracy) {
      if (!map || !window.maptilersdk) return;
      latestMapFix = { lat, lon, accuracy };
      if (!marker) {
        const element = document.createElement('div');
        element.className = 'sgu-gps-marker';
        markerRing = document.createElement('div');
        markerRing.className = 'sgu-gps-accuracy';
        const dot = document.createElement('div');
        dot.className = 'sgu-gps-dot';
        element.append(markerRing, dot);
        marker = new window.maptilersdk.Marker({ element, anchor: 'center' })
          .setLngLat([lon, lat]).addTo(map);
        map.on('zoom', accuracyPixels);
      } else marker.setLngLat([lon, lat]);
      accuracyPixels();
      if (firstFix) {
        firstFix = false;
        map.easeTo({ center: [lon, lat], zoom: Math.max(17, map.getZoom()) });
      }
    }
    function onPosition(position, token) {
      if (!active || token !== generation) return;
      const { latitude: lat, longitude: lon, accuracy } = position.coords || {};
      if (!Number.isFinite(lat) || !Number.isFinite(lon) || lat < -90 || lat > 90 || lon < -180 || lon > 180) {
        setStatus(t.invalid, 'error');
        return;
      }
      latest = { lat, lon, accuracy };
      const shownAccuracy = Number.isFinite(accuracy) && accuracy >= 0 ? formatDistance(accuracy) : '—';
      coordinates.textContent = t.coords + ': ' + lat.toFixed(6) + ', ' + lon.toFixed(6)
        + ' · ' + t.accuracy + ': ±' + shownAccuracy;
      coordinates.hidden = false;
      centerButton.disabled = false;
      const onDiagram = drawDiagram(lat, lon, accuracy);
      drawMap(lat, lon, accuracy);
      setStatus(diagram && !onDiagram ? t.active + ' ' + t.outside : t.active);
      if (!simulatedPosition) {
        showClosest(lat, lon, accuracy);
      }
    }
    function stop(message) {
      generation++;
      active = false;
      if (watchId !== null && navigator.geolocation && navigator.geolocation.clearWatch) {
        navigator.geolocation.clearWatch(watchId);
      }
      watchId = null;
      latest = null;
      latestMapFix = null;
      firstFix = true;
      if (marker) { marker.remove(); marker = null; markerRing = null; }
      if (diagramLayer) diagramLayer.replaceChildren();
      coordinates.hidden = true;
      nearestBox.hidden = true;
      nearestLink.hidden = true;
      startButton.disabled = false;
      stopButton.disabled = true;
      centerButton.disabled = true;
      setStatus(message || t.stopped, message && message !== t.stopped ? 'error' : 'normal');
    }
    function onError(error, token) {
      if (!active || token !== generation) return;
      if (error && error.code === 1) stop(t.denied);
      else if (error && error.code === 2) setStatus(t.unavailable, 'error');
      else if (error && error.code === 3) setStatus(t.timeout);
      else setStatus(t.unavailable, 'error');
    }
    function start() {
      if (active) return;
      if (!navigator.geolocation || !navigator.geolocation.watchPosition) {
        setStatus(t.unsupported, 'error');
        return;
      }
      if (window.isSecureContext === false) {
        setStatus(t.https, 'error');
        return;
      }
      active = true;
      firstFix = true;
      const token = ++generation;
      startButton.disabled = true;
      stopButton.disabled = false;
      centerButton.disabled = true;
      setStatus(t.starting);
      try {
        watchId = navigator.geolocation.watchPosition(
          (position) => onPosition(position, token),
          (error) => onError(error, token),
          { enableHighAccuracy: true, maximumAge: 0, timeout: 20000 }
        );
      } catch (e) {
        stop(t.unavailable);
      }
    }
    function recenter() {
      if (!latest) return;
      if (map) map.easeTo({ center: [latest.lon, latest.lat], zoom: Math.max(17, map.getZoom()) });
      else if (diagram) {
        diagram.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
        if (!drawDiagram(latest.lat, latest.lon, latest.accuracy)) setStatus(t.outside);
      }
    }
    function registerMapClick() {
      if (!map || mapClickRegistered || typeof map.on !== 'function') return;
      mapClickRegistered = true;
      map.on('click', event => {
        if (!placingRangePoint || !event.lngLat) return;
        if (event.originalEvent?.target?.closest?.('.sgu-poi-marker, .sgu-custom-poi-marker')) return;
        placeRangePoint(event.lngLat.lat, event.lngLat.lng);
      });
      map.on('load', () => { renderMapRange(); renderNearbyPoiList(selectedRange); });
      map.on('style.load', renderMapRange);
      map.on('idle', () => { if (rangeNeedsFit && selectedRange) renderMapRange(); });
      updateRangeControls();
      if (selectedRange) renderMapRange();
    }
    function onMapReady(event) {
      if (!event.detail || !event.detail.map) return;
      map = event.detail.map;
      registerMapClick();
      if (latest) drawMap(latest.lat, latest.lon, latest.accuracy);
    }
    // Chon POI ma khong tai lai trang, giu GPS that.
    function selectPoi(poiId, updateHistory = true) {
      const point = points.find(
        (item) => String(item.id) === String(poiId)
      );

      if (!point) return false;
      // Cap nhat POI dang chon trong danh sach.
      document.querySelectorAll('.map-list a[href*="/map?id="]')
        .forEach((link) => {
          try {
            const id = new URL(link.href, window.location.href)
              .searchParams.get('id');

            link.classList.toggle('active', id === String(point.id));
          } catch (_) { }
        });

      // Cap nhat ghim POI tren ban do MapTiler.
      document.querySelectorAll('.sgu-poi-marker')
        .forEach((el) => {
          el.classList.toggle(
            'selected',
            el.dataset.poiId === String(point.id)
          );
        });

      // Cap nhat POI tren so do toa do neu co.
      if (diagram) {
        diagram.querySelectorAll('a[href*="/map?id="]')
          .forEach((link) => {
            const selected = new URL(
              link.getAttribute('href'),
              window.location.href
            ).searchParams.get('id') === String(point.id);

            const pin = link.querySelector('.map-pin');

            if (pin) pin.classList.toggle('active', selected);

            const halo = link.querySelector(
              'circle[data-selection-halo="true"]'
            );

            if (halo) halo.remove();

            if (selected && pin) {
              const ring = document.createElementNS(
                'http://www.w3.org/2000/svg',
                'circle'
              );

              ring.setAttribute('data-selection-halo', 'true');
              ring.setAttribute('cx', pin.getAttribute('cx'));
              ring.setAttribute('cy', pin.getAttribute('cy'));
              ring.setAttribute('r', '33');
              ring.setAttribute('fill', '#149aea22');

              link.insertBefore(ring, pin);
            }
          });
      }

      // Cap nhat thong tin POI va nut nghe thuyet minh.
      const sidebar = document.querySelector('.map-grid aside.panel');

      if (sidebar) {
        const selectedName = sidebar.querySelector('.tip strong');

        if (selectedName) {
          selectedName.textContent = point.name;
        }

        const narrationLink = sidebar.querySelector(
          '.form-actions a[href*="/place?id="]'
        );

        if (narrationLink) {
          narrationLink.href = '/place?id=' +
            encodeURIComponent(point.id);
        }
      }

      const legend = document.querySelector(
        '.map-legend span:last-child'
      );

      if (legend) {
        legend.textContent = point.lat + ', ' + point.lon;
      }

      // Cap nhat URL, khong tai lai trang.
      if (updateHistory && window.history &&
        window.history.pushState) {
        const url = new URL(window.location.href);
        url.searchParams.set('id', String(point.id));

        window.history.pushState(
          window.history.state,
          '',
          url.pathname + url.search + url.hash
        );
      }

      // Select the POI as search center, independent of any live GPS fix.
      drawSelectedPoiRange({ id: point.id, lat: point.lat, lon: point.lon, name: point.name });
      return true;
    }

    window.sguSelectPoi = selectPoi;

    // Xu ly khi chon POI tu danh sach ben phai.
    document.addEventListener('click', (event) => {
      if (event.defaultPrevented || event.button > 0 ||
        event.ctrlKey || event.metaKey ||
        event.shiftKey || event.altKey) return;

      const link = event.target.closest &&
        event.target.closest(
          '.map-list a[href*="/map?id="], ' +
          '#sgu-coordinate-diagram a[href*="/map?id="]'
        );

      if (!link || link.target === '_blank' ||
        link.hasAttribute('download')) return;

      const id = new URL(link.href, window.location.href)
        .searchParams.get('id');

      if (id && selectPoi(id)) {
        event.preventDefault();
      }
    });

    // Ho tro nut Back cua trinh duyet.
    window.addEventListener('popstate', () => {
      const id = new URL(window.location.href)
        .searchParams.get('id');

      if (id) selectPoi(id, false);
      else drawSelectedPoiRange(null);
    });
    nearestLink.addEventListener('click', function (event) {
      const id = new URL(this.href, window.location.href)
        .searchParams.get('id');

      if (id && typeof window.sguSelectPoi === 'function') {
        if (window.sguSelectPoi(id)) {
          event.preventDefault();
        }
      }
    });
    // GPS mo phong: su dung form co san cua nhom
    const simulationForm = typeof document.querySelector === 'function'
      ? document.querySelector('form[action="/simulate"]')
      : null;

    if (simulationForm) {
      simulationForm.addEventListener('submit', (event) => {
        const latInput = simulationForm.querySelector(
          'input[name="latitude"]'
        );

        const lonInput = simulationForm.querySelector(
          'input[name="longitude"]'
        );

        if (!latInput || !lonInput) return;

        const lat = Number(latInput.value);
        const lon = Number(lonInput.value);

        if (
          !latInput.value.trim() ||
          !lonInput.value.trim() ||
          !Number.isFinite(lat) ||
          !Number.isFinite(lon) ||
          lat < -90 || lat > 90 ||
          lon < -180 || lon > 180
        ) {
          event.preventDefault();
          alert('Tọa độ GPS mô phỏng không hợp lệ.');
          return;
        }

        event.preventDefault();

        simulatedPosition = { lat, lon };

        const distances = points.map((point) => ({
          point,
          distance: haversine(
            lat, lon, point.lat, point.lon
          )
        })).sort((a, b) => a.distance - b.distance);

        let result = document.getElementById(
          'sgu-simulation-distances'
        );

        if (!result) {
          result = document.createElement('div');
          result.id = 'sgu-simulation-distances';
          simulationForm.after(result);
        }

        result.replaceChildren();

        distances.forEach(({ point, distance }) => {
          const row = document.createElement('p');
          row.textContent =
            point.name + ': ' + formatDistance(distance);
          result.appendChild(row);
        });

        if (map) {
          map.easeTo({
            center: [lon, lat],
            zoom: 18
          });
        }

        // GPS mo phong co sai so gia dinh bang 0
        showClosest(lat, lon, 0);
      });
    }
    startButton.addEventListener('click', start);
    stopButton.addEventListener('click', () => stop());
    centerButton.addEventListener('click', recenter);
    document.addEventListener('sgu:map-ready', onMapReady);
    window.addEventListener('pagehide', () => { if (active) stop(); });
    if (rangeSelect) {
      for (const point of points) {
        const option = document.createElement('option');
        option.value = String(point.id);
        option.textContent = point.name;
        rangeSelect.appendChild(option);
      }
      rangeSelect.addEventListener('change', () => {
        if (rangeSelect.value) selectPoi(rangeSelect.value);
        else drawSelectedPoiRange(null);
      });
    }
    if (rangeAdd) rangeAdd.addEventListener('click', () => {
      placingRangePoint = !placingRangePoint;
      updateRangeControls();
    });
    if (rangeClear) rangeClear.addEventListener('click', () => drawSelectedPoiRange(null));
    if (diagram) diagram.addEventListener('click', event => {
      if (!placingRangePoint || event.target.closest?.('a')) return;
      const matrix = diagram.getScreenCTM();
      if (!matrix) return;
      const p = diagram.createSVGPoint();
      p.x = event.clientX; p.y = event.clientY;
      const xy = p.matrixTransform(matrix.inverse()), d = diagram.dataset;
      const lon = Number(d.minLon) + (xy.x - 70) / 620 * (Number(d.maxLon) - Number(d.minLon));
      const lat = Number(d.minLat) + (390 - xy.y) / 290 * (Number(d.maxLat) - Number(d.minLat));
      placeRangePoint(lat, lon);
    });
    function refreshRangeSearch() {
      if (rangeRadiusInput) {
        rangeRadiusInput.value = String(getRangeMeters());
      }
      updateRangeControls();
      if (selectedRange) {
        rangeNeedsFit = true;
        renderNearbyPoiList(selectedRange);
        renderDiagramRange();
        renderMapRange();
      }
    }

    if (rangeRadiusInput) {
      rangeRadiusInput.addEventListener('input', refreshRangeSearch);
      rangeRadiusInput.addEventListener('change', refreshRangeSearch);
    }
    registerMapClick();
    updateRangeControls();
    if (window.location && window.location.href) {
      const initialPoiId = new URL(window.location.href).searchParams.get('id');
      if (initialPoiId) selectPoi(initialPoiId, false);
    }
    if (map && latest) drawMap(latest.lat, latest.lon, latest.accuracy);
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
  else init();
})();
