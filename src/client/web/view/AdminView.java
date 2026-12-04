package web.view;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import core.Data;
import core.Http;
import core.Settings;
import web.DTO.ClientSessionDTO;
import static web.view.Html.area;
import static web.view.Html.e;
import static web.view.Html.excerpt;
import static web.view.Html.hidden;
import static web.view.Html.icon;
import static web.view.Html.input;
import static web.view.Html.link;
import static web.view.Html.seconds;
import static web.view.Html.select;
public final class AdminView {
    private final Settings s;
    private final Layout layout;
    public AdminView(Settings s) {
        this.s=s;
        this.layout=new Layout(s);
    }
    
public String login(ClientSessionDTO ss, String error, String username) {
    // Only the login-page presentation changes. Authentication and CSRF remain unchanged.
    return "<section class=\"login-grid\" aria-label=\"Đăng nhập quản trị\">"
        + "<div class=\"login-brand\">"
        + "<img src=\"/assets/logo-sgu.png\" alt=\"Logo Trường Đại học Sài Gòn\" width=\"68\" height=\"68\">"
        + "<strong>Trường Đại học Sài Gòn</strong>"
        + "</div>"
        + "<h1>Đăng nhập quản trị</h1>"
        + "<p class=\"login-description\"></p>"
        + (error == null || error.isBlank() ? "" : layout.error(error))
        + "<form method=\"post\" action=\"/login\" class=\"login-auth-form\">"
        + hidden("csrf", ss.csrf)
        + input("Tên đăng nhập", "username", username, "text",
                "required maxlength=\"50\" autocomplete=\"username\" placeholder=\"Nhập tên đăng nhập\"")
        + input("Mật khẩu", "password", "", "password",
                "required autocomplete=\"current-password\" placeholder=\"Nhập mật khẩu\"")
        + "<div style=\"text-align:right; margin-bottom:12px;\">"
        + "<a href=\"/forgot-password\" "
        + "style=\"color:#2563eb; text-decoration:none; font-weight:500;\">"
        + "Quên mật khẩu?</a>"
        + "</div>"
        + "<button class=\"btn login-submit\" type=\"submit\"> "
        + icon("lock") + "Đăng nhập</button>"
        + "</form>"
        + "</section>";
}

private static String dashboardMetric(String style, String label, long number,
                                      String ico, String description) {
    return "<div class=\"dash-stat " + style + "\">"
            + "<div class=\"dash-stat-heading\">" + icon(ico)
            + "<span>" + e(description) + "</span></div>"
            + "<strong>" + number + "</strong><span class=\"dash-stat-label\">"
            + e(label) + "</span></div>";
}

public String forgotPassword(ClientSessionDTO ss, String error) {
    return "<section class=\"login-grid\" aria-label=\"Khôi phục mật khẩu\">"
        + "<div class=\"login-brand\">"
        + "<img src=\"/assets/logo-sgu.png\" alt=\"Logo Trường Đại học Sài Gòn\" width=\"68\" height=\"68\">"
        + "<strong>Trường Đại học Sài Gòn</strong>"
        + "</div>"
        + "<h1>Quên mật khẩu</h1>"
        + "<p class=\"login-description\">Nhập email đã đăng ký tài khoản quản trị để nhận mã OTP.</p>"
        + (error == null || error.isBlank() ? "" : layout.error(error))
        + "<form method=\"post\" action=\"/forgot-password\" class=\"login-auth-form\">"
        + hidden("csrf", ss.csrf)
        + input("Email quản trị", "email", "", "email",
                "required maxlength=\"254\" autocomplete=\"email\" placeholder=\"Nhập địa chỉ Gmail\"")
        + "<button class=\"btn login-submit\" type=\"submit\">Gửi mã OTP</button>"
        + "</form>"
        + "<div style=\"text-align:center; margin-top:16px;\">"
        + link("/login", "Quay lại đăng nhập", "")
        + "</div>"
        + "</section>";
}

public String overview(ClientSessionDTO ss, List<Map<String,Object>> pois,
                       List<Map<String,Object>> contents, List<Map<String,Object>> langs) {
    long shown = pois.stream().filter(p -> Data.bool(p, "visible", true)).count();

    StringBuilder b = new StringBuilder();
    // The welcome banner is deliberately omitted on the overview page.
    // All dashboard statistics, links and visitor polling remain unchanged.
    b.append("<section class=\"dash-stats\" aria-label=\"Tổng quan dữ liệu\">")
     .append(dashboardMetric("stat-blue", "Địa điểm", pois.size(), "pin", "Tổng số POI"))
     .append(dashboardMetric("stat-green", "Đang hiển thị", shown, "map", "Khách có thể xem"))
     .append(dashboardMetric("stat-violet", "Bài thuyết minh", contents.size(), "book", "Nội dung đã tạo"))
     .append(dashboardMetric("stat-orange", "Ngôn ngữ", langs.size(), "globe", "Đang hỗ trợ"))
     .append("</section>");

    // Online counters are populated by a 5-second Client poll. Never invent LIVE values.
    b.append("<section class=\"visitor-live-strip\" aria-label=\"Người dùng trực tuyến\">"
        + "<div class=\"visitor-live-heading\"><h2>Khách tham quan trực tuyến</h2>"
        + "<p data-visitor-note>Đang kiểm tra dịch vụ người dùng…</p></div>"
        + "<div class=\"visitor-live-cards\">"
        + "<div class=\"visitor-live-card\"><span>Đang truy cập</span><strong data-online-count>—</strong></div>"
        + "<div class=\"visitor-live-card visitor-listening\"><span>Đang nghe thuyết minh</span>"
        + "<strong data-listening-count>—</strong></div></div>"
        + link("/admin/users", "Thống kê và báo cáo →", "visitor-live-link") + "</section>");

    b.append("<section class=\"admin-action-panel\"><h2>")
     .append(icon("plus")).append("Thao tác nhanh</h2><div class=\"admin-actions\">")
     .append(link("/admin/poi", icon("pin") + "Thêm địa điểm", "dash-action action-blue"))
     .append(link("/admin/content", icon("book") + "Thêm thuyết minh", "dash-action action-green"))
     .append(link("/admin/contents", icon("audio") + "Quản lý audio", "dash-action action-violet"))
     .append(link("/admin/event-routes", icon("map") + "Đường đi tân sinh viên", "dash-action action-blue"))
     .append(link("/status", icon("cloud") + "Kiểm tra API", "dash-action action-light"))
     .append("</div></section>");

    // These figures are derived from POI, narration and language APIs.
    // The group has not supplied a listening-analytics API, so we do not
    // draw fictitious 7-day play counts or a fabricated activity feed.
    Map<Long, Integer> countByPoi = new HashMap<>();
    for (var n : contents) {
        long id = Data.id(n, "poiId");
        countByPoi.merge(id, 1, Integer::sum);
    }
    b.append("<div class=\"admin-insights\"><section class=\"dash-panel\">"
            + "<div class=\"dash-panel-title\"><h2>").append(icon("book"))
     .append("Mức độ phủ thuyết minh</h2><span>Theo POI và ngôn ngữ</span></div>");
    if (pois.isEmpty()) {
        b.append("<p class=\"dash-empty\">Chưa có địa điểm. Hãy thêm POI để bắt đầu.</p>");
    } else {
        int denominator = Math.max(langs.size(), 1);
        int shownRows = 0;
        for (var p : pois) {
            if (shownRows++ == 6) break;
            int count = countByPoi.getOrDefault(Data.id(p, "id"), 0);
            int width = Math.max(0, Math.min(100, (int) Math.round(count * 100.0 / denominator)));
            b.append("<div class=\"coverage-row\"><div class=\"coverage-label\"><strong>")
             .append(e(Data.text(p,"poiName"))).append("</strong><span>")
             .append(count).append(" / ").append(langs.size())
             .append(" ngôn ngữ</span></div><div class=\"coverage-track\"><span style=\"width:")
             .append(width).append("%\"></span></div></div>");
        }
    }
    b.append("<div class=\"dash-panel-footer\">")
     .append(link("/admin/pois", "Xem danh sách địa điểm →", "dash-text-link"))
     .append("</div></section>");

    Map<Long,String> names = new HashMap<>();
    for (var p:pois) names.put(Data.id(p,"id"), Data.text(p,"poiName"));
    b.append("<section class=\"dash-panel\"><div class=\"dash-panel-title\"><h2>")
     .append(icon("audio")).append("Thuyết minh đang quản lý</h2>"
            + "<span>Nội dung hiện có</span></div>");
    if (contents.isEmpty()) {
        b.append("<p class=\"dash-empty\">Chưa có bài thuyết minh nào. Bạn có thể tạo bài đầu tiên.</p>");
    } else {
        int rows = 0;
        for (var n : contents) {
            if (rows++ == 5) break;
            b.append("<a class=\"dash-story-row\" href=\"/admin/content?id=")
             .append(Data.id(n,"id")).append("\"><span class=\"dash-story-icon\">")
             .append(icon("book")).append("</span><span class=\"dash-story-text\"><strong>")
             .append(e(Data.text(n,"title"))).append("</strong><small>")
             .append(e(names.getOrDefault(Data.id(n,"poiId"), "POI #" + n.get("poiId"))))
             .append(" · ").append(e(Data.text(n,"languageName")))
             .append("</small></span><span class=\"dash-story-chevron\">›</span></a>");
        }
    }
    b.append("<div class=\"dash-panel-footer\">")
     .append(link("/admin/contents", "Quản lý tất cả bài thuyết minh →", "dash-text-link"))
     .append("</div></section></div>");

    return b.toString();
}

    /** Separate route: audio and contents must never share the same highlighted menu item. */
    public String audios(ClientSessionDTO ss,List<Map<String,Object>> contents,
                         List<Map<String,Object>> pois) {
        Map<Long,String> names = new HashMap<>();
        for(var p:pois) names.put(Data.id(p,"id"),Data.text(p,"poiName"));
        StringBuilder b=new StringBuilder(layout.adminNav(ss,"contents")
            + "<div class=\"section-header\"><div><h2>Quản lý audio</h2>"
            + "<p></p></div>"
            + link("/admin/contents","Quản lý nội dung","btn btn-light") + "</div>"
            + "<section class=\"panel\"><div class=\"table-wrap\"><table class=\"data-table\">"
            + "<thead><tr><th>Bài thuyết minh</th><th>Địa điểm</th><th>Ngôn ngữ</th><th>Thao tác</th>"
            + "</tr></thead><tbody>");
        for(var n:contents) {
            long id=Data.id(n,"id"), poiId=Data.id(n,"poiId");
            b.append("<tr><td><strong>").append(e(n.get("title"))).append("</strong></td>"
               + "<td>").append(e(names.getOrDefault(poiId,"POI #"+poiId))).append("</td>"
               + "<td>").append(e(n.get("languageName"))).append("</td><td>")
             .append(link("/admin/content?id="+id+"&from=audio",icon("audio")+" Tải / thay MP3",
                     "btn btn-light btn-small"))
             .append("</td></tr>");
        }
        if(contents.isEmpty())b.append("<tr><td colspan=\"4\">Chưa có bài thuyết minh. "
             + "Hãy tạo nội dung trước khi tải MP3.</td></tr>");
        return b.append("</tbody></table></div></section>").toString();
    }
    /** UC-19: the admin POI API returns the current catalogue, including hidden POIs. */
    private String poiCountSection(List<Map<String,Object>> pois) {
        long shown = pois.stream().filter(p -> Data.bool(p, "visible", true)).count();
        Map<String,long[]> areas = new TreeMap<>();
        for (Map<String,Object> poi : pois) {
            String areaName = Data.text(poi, "areaName").trim();
            if (areaName.isEmpty()) areaName = "Chưa phân khu";
            long[] counts = areas.computeIfAbsent(areaName, ignored -> new long[2]);
            counts[0]++;
            if (Data.bool(poi, "visible", true)) counts[1]++;
        }
        StringBuilder b = new StringBuilder("""
                <section class="panel sgu-poi-statistics" id="poi-statistics">
                  <div class="report-heading"><div>
                    <h2>Thống kê số lượng POI</h2>
                    <p>Dữ liệu hiện tại từ danh sách địa điểm quản trị, bao gồm POI đã ẩn.</p>
                  </div></div>
                  <div class="report-metrics">
                """);
        b.append("<div class=\"report-metric\"><span>Tổng số POI</span><strong>")
         .append(pois.size()).append("</strong></div>")
         .append("<div class=\"report-metric\"><span>Đang hiển thị</span><strong>")
         .append(shown).append("</strong></div>")
         .append("<div class=\"report-metric\"><span>Đã ẩn</span><strong>")
         .append(pois.size()-shown).append("</strong></div>")
         .append("<div class=\"report-metric\"><span>Số khu vực</span><strong>")
         .append(areas.size()).append("</strong></div></div>");
        b.append("""
                <h3 class="report-subheading">Phân bố POI theo khu vực</h3>
                <div class="table-wrap"><table class="data-table">
                  <thead><tr><th>Khu vực</th><th>Tổng POI</th><th>Đang hiển thị</th><th>Đã ẩn</th></tr></thead>
                  <tbody>
                """);
        for (Map.Entry<String,long[]> area : areas.entrySet()) {
            long[] counts = area.getValue();
            b.append("<tr><td>").append(e(area.getKey())).append("</td><td>")
             .append(counts[0]).append("</td><td>").append(counts[1])
             .append("</td><td>").append(counts[0]-counts[1]).append("</td></tr>");
        }
        if (areas.isEmpty()) b.append("<tr><td colspan=\"4\">Chưa có POI trong hệ thống.</td></tr>");
        return b.append("</tbody></table></div></section>").toString();
    }

    /** UC-21: report combines current POI count and filtered historical listening logs. */
    private String summaryReportSection(List<Map<String,Object>> pois,
                                        List<Map<String,Object>> languages) {
        long shown = pois.stream().filter(p -> Data.bool(p, "visible", true)).count();
        StringBuilder b = new StringBuilder();
        b.append("<section class=\"panel sgu-report\" id=\"summary-report\" data-poi-total=\"")
         .append(pois.size()).append("\" data-poi-visible=\"").append(shown)
         .append("\"><div class=\"report-heading\"><div><h2>Xem và xuất báo cáo tổng hợp</h2>")
         .append("<p>Lọc theo ngày, POI và ngôn ngữ; xem kết quả hoặc xuất báo cáo.</p>")
         .append("</div></div><form id=\"report-filter\" class=\"report-filter\">")
         .append("""
                <div class="report-filter-grid">
                  <label class="report-field">Từ ngày<input type="date" name="from" required></label>
                  <label class="report-field">Đến ngày<input type="date" name="to" required></label>
                  <label class="report-field">Địa điểm<select name="poiId" id="report-poi">
                    <option value="">Tất cả địa điểm</option>
                """);
        for (var poi : pois) {
            b.append("<option value=\"").append(Data.id(poi,"id"))
             .append("\" data-visible=\"").append(Data.bool(poi,"visible",true) ? "1" : "0")
             .append("\">").append(e(Data.text(poi,"poiName"))).append("</option>");
        }
        b.append("""
                   </select></label>
                   <label class="report-field">Ngôn ngữ<select name="languageCode" id="report-language">
                     <option value="">Tất cả ngôn ngữ</option>
                """);
        for (var language : languages) {
            String code = Data.text(language,"languageCode").toLowerCase(Locale.ROOT);
            if (!Set.of("vi", "en", "zh", "ko").contains(code)) continue;
            b.append("<option value=\"").append(e(code)).append("\">")
             .append(e(Data.text(language,"languageName"))).append("</option>");
        }
        b.append("""
                    </select></label>
                  </div>
                  <div class="report-actions">
                    <button class="btn" type="submit" id="report-load">Xem báo cáo</button>
                    <button class="btn btn-light" type="button" id="report-export-csv" disabled>Xuất CSV (Excel)</button>
                    <button class="btn btn-light" type="button" id="report-print" disabled>In / Lưu PDF</button>
                  </div>
                </form>
                <p class="report-feedback" id="report-feedback" role="status" aria-live="polite">Chọn bộ lọc và nhấn “Xem báo cáo”.</p>
                <div class="report-printable">
                  <div class="report-print-title">
                    <h3>BÁO CÁO TỔNG HỢP · SGU AUDIO GUIDE</h3>
                    <p id="report-period">Chưa tải dữ liệu</p>
                    <p id="report-selection"></p>
                  </div>
                  <div class="report-metrics">
                    <div class="report-metric"><span id="report-poi-count-label">POI hiện tại</span><strong id="report-poi-count">—</strong></div>
                    <div class="report-metric"><span>POI hiển thị</span><strong id="report-poi-visible">—</strong></div>
                    <div class="report-metric"><span>Lượt nghe</span><strong id="report-listens">—</strong></div>
                    <div class="report-metric"><span>Phiên có nghe</span><strong id="report-sessions">—</strong></div>
                    <div class="report-metric"><span>Lượt truy cập</span><strong id="report-visitors">—</strong></div>
                  </div>
                  <p class="report-disclaimer">Số POI là dữ liệu hiện tại. Lượt truy cập là số phiên ẩn danh trong khoảng ngày chọn, không lọc theo POI/ngôn ngữ và không phải số người duy nhất. Lượt nghe và phiên có nghe áp dụng cả ba bộ lọc thời gian, POI và ngôn ngữ.</p>
                  <h3 class="report-subheading">Chi tiết hoạt động thuyết minh</h3>
                  <div class="table-wrap"><table class="data-table">
                    <thead><tr><th>Ngày</th><th>Địa điểm</th><th>Ngôn ngữ</th><th>Lượt nghe</th><th>Phiên có nghe</th></tr></thead>
                    <tbody id="report-rows"><tr><td colspan="5">Chưa tải báo cáo.</td></tr></tbody>
                  </table></div>
                </div>
                </section>
                <script src="/assets/sgu-reports.js" defer></script>
                """);
        return b.toString();
    }

        private String visitorHistorySection(
            Map<String,Object> history,
            Map<String,String> filters
    ) {
        String from = filters.getOrDefault("from", "");
        String to = filters.getOrDefault("to", "");
        StringBuilder b = new StringBuilder("""
                <section class="panel" id="visitor-history">
                  <div class="report-heading"><div>
                    <h2>Thống kê số lượng người truy cập</h2>
                    <p>Thống kê theo phiên truy cập ẩn danh, không phải số người duy nhất.</p>
                  </div></div>
                  <form action="/admin/users#visitor-history" method="get" class="visitor-history-form">
                    <div class="visitor-history-grid">
                      <label class="visitor-history-field"><span>Từ ngày</span>
                """);
        b.append("<input type=\"date\" name=\"from\" required value=\"")
         .append(e(from)).append("\"></label>")
         .append("<label class=\"visitor-history-field\"><span>Đến ngày</span>")
         .append("<input type=\"date\" name=\"to\" required value=\"")
         .append(e(to)).append("\"></label>")
         .append("""
                    </div>
                    <div class="visitor-history-actions">
                      <button class="btn" type="submit">Xem thống kê truy cập</button>
                    </div>
                  </form>
                """);

        if (history.containsKey("error")) {
            b.append("<p class=\"visitor-history-error\" role=\"alert\">")
             .append(e(history.get("error"))).append("</p>");
        } else {
            b.append("<div class=\"visitor-history-total\"><span>Tổng lượt truy cập trong kỳ</span><strong>")
             .append(e(history.get("totalVisits")))
             .append("</strong></div><p class=\"visitor-history-help\">Kỳ thống kê: ")
             .append(e(history.get("from")))
             .append(" đến ").append(e(history.get("to")))
             .append(" (UTC+7). Mỗi phiên tham quan được tính một lượt.</p>")
             .append("<h3 class=\"report-subheading\">Chi tiết lượt truy cập</h3>")
             .append("<div class=\"visitor-history-scroll\"><table class=\"data-table\"><thead><tr>")
             .append("<th>Thời gian</th><th>Lượt truy cập</th></tr></thead><tbody>");
            List<Map<String,Object>> rows = Data.list(history.get("rows"));
            for (var row : rows) {
                b.append("<tr><td>").append(e(row.get("label")))
                 .append("</td><td>").append(e(row.get("visits"))).append("</td></tr>");
            }
            if (rows.isEmpty()) {
                b.append("<tr><td colspan=\"2\">Chưa có lượt truy cập trong kỳ đã chọn.</td></tr>");
            }
            b.append("</tbody></table></div>");
        }
        return b.append("</section>").toString();
    }

        public String users(
            List<Map<String, Object>> pois,
            List<Map<String, Object>> languages,
            Map<String, Object> visitorHistory,
            Map<String, String> filters
    ) {
        StringBuilder b = new StringBuilder(users());
        b.append(poiCountSection(pois));
        b.append(visitorHistorySection(visitorHistory, filters));

        b.append("""
                <section class="panel" id="listening-history">
                  <h2>Lịch sử lượt nghe</h2>
                  <p>Thống kê theo thời gian, địa điểm và ngôn ngữ.</p>

                  <form id="listening-filter">
                    <div class="form-grid stats-filter-grid">
                      <label class="stats-filter-field"><span>Từ ngày</span>
                        <input type="date" name="from" required>
                      </label>
                      <label class="stats-filter-field"><span>Đến ngày</span>
                        <input type="date" name="to" required>
                      </label>
                      <label class="stats-filter-field"><span>Địa điểm</span>
                        <select name="poiId">
                          <option value="">Tất cả địa điểm</option>
                """);

        for (var poi : pois) {
            b.append("<option value=\"")
                    .append(Data.id(poi, "id"))
                    .append("\">")
                    .append(e(Data.text(poi, "poiName")))
                    .append("</option>");
        }

        b.append("""
                        </select>
                      </label>
                      <label class="stats-filter-field"><span>Ngôn ngữ</span>
                        <select name="languageCode">
                          <option value="">Tất cả ngôn ngữ</option>
                """);

        for (var language : languages) {
            b.append("<option value=\"")
                    .append(e(Data.text(language, "languageCode")))
                    .append("\">")
                    .append(e(Data.text(language, "languageName")))
                    .append("</option>");
        }

        b.append("""
                        </select>
                      </label>
                    </div>
                    <div class="form-actions">
                      <button class="btn stats-filter-submit" type="submit"><svg aria-hidden="true" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"><path d="M5 19v-5M12 19V9M19 19V4"/></svg>Xem thống kê</button>
                    </div>
                  </form>

                  <p id="listening-message" role="status" aria-live="polite"></p>

                  <div class="visitor-users-summary">
                    <div class="visitor-users-tile">
                      <span>Tổng lượt nghe</span>
                      <strong id="history-listens">—</strong>
                    </div>
                    <div class="visitor-users-tile">
                      <span>Số phiên có nghe</span>
                      <strong id="history-sessions">—</strong>
                    </div>
                  </div>

                  <p class="help">

                  </p>

                  <div class="table-wrap">
                    <table class="data-table">
                      <thead>
                        <tr>
                          <th>Ngày</th>
                          <th>Địa điểm</th>
                          <th>Ngôn ngữ</th>
                          <th>Lượt nghe</th>
                          <th>Phiên có nghe</th>
                        </tr>
                      </thead>
                      <tbody id="listening-rows"></tbody>
                    </table>
                  </div>
                </section>
                <script src="/assets/sgu-table-pagination.js" defer></script>
                <script src="/assets/listening-stats.js" defer></script>
                """);

        b.append(summaryReportSection(pois, languages));
        return b.toString();
    }

    /** Anonymous live counts. Omit the old empty panel; show errors only when present. */
    public String users() {
        return "<div class=\"section-header\"><div><h2>Thống kê và báo cáo</h2>"
            + "<p>Thống kê POI, phiên tham quan và hoạt động nghe thuyết minh.</p></div></div>"
            + "<section class=\"visitor-users-summary\">"
            + "<div class=\"visitor-users-tile\"><span>Đang truy cập</span><strong data-online-count>—</strong></div>"
            + "<div class=\"visitor-users-tile listening\"><span>Đang nghe</span>"
            + "<strong data-listening-count>—</strong></div></section>"
            + "<p class=\"visitor-status-note\" data-visitor-note role=\"status\" aria-live=\"polite\"></p>";
    }

    public String pois(ClientSessionDTO ss,List<Map<String,Object>> pois,String q) {
        StringBuilder table=new StringBuilder("<div class=\"table-wrap\"><table class=\"data-table\"><thead><tr><th>Địa điểm</th><th>Khu vực</th><th>GPS</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>");
        String term=q.toLowerCase(Locale.ROOT);
        for(var p:pois) {
            if(!(Data.text(p,"poiName")+Data.text(p,"poiCode")).toLowerCase(Locale.ROOT).contains(term))continue;
            long id=Data.id(p,"id");
            boolean visible=Data.bool(p,"visible",true);
            table.append("<tr><td><img class=\"table-avatar\" src=\"").append(VisitorView.picture(p)).append("\" alt=\"\"><strong>").append(e(p.get("poiName"))).append("</strong><small>").append(e(p.get("poiCode"))).append("</small></td><td data-label=\"Khu vực\">").append(e(p.get("areaName"))).append("</td><td data-label=\"GPS\"><span>").append(e(p.get("latitude"))).append(", ").append(e(p.get("longitude"))).append("</span><small>Bán kính ").append(e(p.get("triggerRadiusM"))).append(" m</small></td><td><span class=\"tag ").append(visible?"tag-green":"tag-muted").append("\">").append(visible?"Đang hiển thị":"Đã ẩn").append("</span></td><td><div class=\"row-actions\">").append(link("/admin/poi?id="+id,icon("edit")+"Sửa","btn btn-light btn-small")).append(link("/admin/poi/visibility?id="+id,visible?"Ẩn":"Hiện","btn btn-light btn-small")).append("</div></td></tr>");
        }
        table.append("</tbody></table></div>");
        return layout.adminNav(ss,"pois")+"<div class=\"section-header\"><div><h2>Danh sách POI</h2></div>"
    + "<div class=\"poi-distance-actions\"><button type=\"button\" class=\"btn btn-light\" id=\"btn-poi-distance\" aria-expanded=\"false\" aria-controls=\"poi-distance-panel\">Tính khoảng cách</button>"
    + link("/admin/poi", icon("plus")+"Thêm POI", "btn") + "</div>"
    + "</div>" +poiDistancePanel(pois)+VisitorView.search("/admin/pois",q,"Tìm theo tên hoặc mã POI...")+(pois.isEmpty()?"<div class=\"empty\">Chưa có POI. Hãy thêm địa điểm đầu tiên.</div>":table);
    }
    private String poiDistancePanel(List<Map<String,Object>> pois) {
        StringBuilder options = new StringBuilder("<option value=\"\">-- Chọn địa điểm --</option>");
        for (var p : pois) {
            options.append("<option value=\"").append(Data.id(p,"id"))
                .append("\" data-lat=\"").append(e(Data.text(p,"latitude")))
                .append("\" data-lon=\"").append(e(Data.text(p,"longitude")))
                .append("\">").append(e(Data.text(p,"poiName")))
                .append(" (").append(e(Data.text(p,"poiCode"))).append(")</option>");
        }
        return "<section class=\"panel poi-distance-panel\" id=\"poi-distance-panel\" hidden>"
            + "<h3>Tính khoảng cách giữa hai POI</h3>"
            + "<p class=\"help\">Khoảng cách đường chim bay dựa trên tọa độ GPS.</p>"
            + "<div class=\"poi-distance-grid\"><div>"
            + "<label for=\"poi-distance-start\">Điểm bắt đầu</label>"
            + "<select id=\"poi-distance-start\">" + options + "</select></div><div>"
            + "<label for=\"poi-distance-end\">Điểm kết thúc</label>"
            + "<select id=\"poi-distance-end\">" + options + "</select></div></div>"
            + "<div class=\"poi-distance-actions\">"
            + "<button type=\"button\" class=\"btn\" id=\"poi-distance-calculate\">Tính khoảng cách</button>"
            + "<button type=\"button\" class=\"btn btn-light\" id=\"poi-distance-close\">Đóng</button></div>"
            + "<div id=\"poi-distance-result\" class=\"poi-distance-result\" role=\"status\" hidden></div>"
            + "</section><script src=\"/assets/poi-distance.js\" defer></script>";
    }

    public String poiForm(ClientSessionDTO ss, Map<String,Object> value,
            List<Map<String,Object>> areas, List<Map<String,Object>> images, String error) {
        long id=value.containsKey("id") ? Data.id(value,"id") : 0;
        StringBuilder photoSection=new StringBuilder("<div class=\"poi-photo-section full\">"
                + "<h3>Hình ảnh địa điểm</h3>"
                + "<p class=\"help\">Chọn 1 ảnh JPG, PNG hoặc WebP (tối đa 5 MB) cho mỗi lần lưu."
                + " Có thể thêm ảnh khác khi chỉnh sửa địa điểm, tối đa 10 ảnh.</p>"
                + "<label class=\"poi-photo-picker\" for=\"poi-image-input\">"
                + icon("cloud") + "<span>Chọn hình ảnh từ máy tính</span>"
                + "<input id=\"poi-image-input\" name=\"poiImage\" type=\"file\""
                + " accept=\"image/jpeg,image/png,image/webp\"></label>"
                + "<div class=\"poi-photo-preview\" id=\"poi-image-preview\" hidden>"
                + "<img alt=\"Ảnh sắp tải lên\" id=\"poi-image-preview-img\">"
                + "<span id=\"poi-image-filename\"></span>"
                + "<button type=\"button\" class=\"btn btn-light btn-small\" id=\"poi-image-clear\">Bỏ chọn</button>"
                + "</div><p class=\"poi-photo-error\" id=\"poi-image-error\" role=\"alert\" hidden></p>");
        StringBuilder deleteForms=new StringBuilder();
        if(!images.isEmpty()) {
            photoSection.append("<div class=\"poi-photo-gallery\" aria-label=\"Ảnh địa điểm đã lưu\">");
            for(var image:images) {
                long imageId=Data.id(image,"id");
                String url=Data.text(image,"fileUrl");
                String src=url.startsWith("https://")?e(url):"/media/admin/poi/"+id+"/"+imageId;
                String formId="poi-image-delete-"+imageId;
                photoSection.append("<div class=\"poi-photo-card\"><img loading=\"lazy\" src=\"")
                        .append(src).append("\" alt=\"Ảnh của địa điểm\">")
                        .append("<span>Ảnh ").append(e(image.get("sortOrder"))).append("</span>")
                        .append("<button class=\"btn btn-light btn-small\" type=\"submit\" form=\"")
                        .append(formId).append("\">Xóa ảnh</button></div>");
                deleteForms.append("<form method=\"post\" action=\"/admin/poi/image/delete\""
                        + " class=\"poi-photo-delete-form\" id=\"").append(formId).append("\">"
                        + hidden("csrf",ss.csrf)+hidden("id",id)+hidden("imageId",imageId)+"</form>");
            }
            photoSection.append("</div>");
        } else if(id>0) {
            photoSection.append("<p class=\"help\">Địa điểm này chưa có ảnh.</p>");
        }
        photoSection.append("</div>");
        return layout.adminNav(ss,"pois")
                + "<div class=\"narrow\"><section class=\"panel\"><span class=\"eyebrow\"></span><h2>"
                + (id==0?"Thêm địa điểm":"Chỉnh sửa địa điểm")+"</h2><p class=\"help\"></p>"
                + (error.isBlank()?"":layout.error(error))
                + "<form method=\"post\" enctype=\"multipart/form-data\" action=\"/admin/poi/save\">"
                + hidden("csrf",ss.csrf)+hidden("id",id)+"<div class=\"form-grid\">"
                + input("Mã POI","poiCode",value.get("poiCode"),"text","required maxlength=\"50\" placeholder=\"SGU-004\"")
                + input("Tên địa điểm","poiName",value.get("poiName"),"text","required maxlength=\"200\"")
                + "<div class=\"full\">"+select("Khu vực","areaId",areas,"areaName",
                        value.getOrDefault("areaId",areas.isEmpty()?0:areas.getFirst().get("id")),false)+"</div>"
                + "<div class=\"full\">"+area("Mô tả địa điểm","description",value.get("description"),4)+"</div>"
                + input("Vĩ độ","latitude",value.get("latitude"),"number","required min=\"-90\" max=\"90\" step=\"0.0000001\"")
                + input("Kinh độ","longitude",value.get("longitude"),"number","required min=\"-180\" max=\"180\" step=\"0.0000001\"")
                + input("Bán kính kích hoạt (m)","triggerRadiusM",value.get("triggerRadiusM"),"number",
                        "required min=\"0.01\" max=\"999999.99\" step=\"0.01\"")
                + photoSection + "</div><div class=\"form-actions\"><button class=\"btn\">"
                + icon("check")+"Lưu POI</button>"+link("/admin/pois","Hủy","btn btn-light")
                + "</div></form>"+deleteForms+"</section></div>";
    }
    public String confirmVisibility(ClientSessionDTO ss,Map<String,Object> poi) {
        boolean visible=Data.bool(poi,"visible",true);
        return layout.adminNav(ss,"pois")+"<section class=\"panel narrow\"><h2>"+(visible?"Ẩn địa điểm?":"Hiển thị lại địa điểm?")+"</h2><h3>"+e(poi.get("poiName"))+"</h3><p>"+(visible?"POI sẽ không còn hiển thị cho khách. Dữ liệu và lịch sử không bị xóa.":"POI sẽ xuất hiện trở lại khi khu vực cũng đang được hiển thị.")+"</p><form method=\"post\" action=\"/admin/poi/visibility\">"+hidden("csrf",ss.csrf)+hidden("id",poi.get("id"))+hidden("visible",!visible)+"<div class=\"form-actions\"><button class=\"btn "+(visible?"btn-danger":"")+"\">"+(visible?"Xác nhận ẩn":"Xác nhận hiển thị")+"</button>"+link("/admin/pois","Hủy","btn btn-light")+"</div></form></section>";
    }
    public String contents(ClientSessionDTO ss,List<Map<String,Object>> contents,List<Map<String,Object>> pois,String q) {
        Map<Long,String> names=new HashMap<>();
        pois.forEach(m->names.put(Data.id(m,"id"),Data.text(m,"poiName")));
        StringBuilder b=new StringBuilder("<div class=\"table-wrap\"><table class=\"data-table\"><thead><tr><th>Bài thuyết minh</th><th>Địa điểm</th><th>Ngôn ngữ</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>");
        for(var n:contents) {
            String poi=names.getOrDefault(Data.id(n,"poiId"),"POI #"+n.get("poiId"));
            if(!(Data.text(n,"title")+poi).toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT)))continue;
            b.append("<tr><td><strong>").append(e(n.get("title"))).append("</strong><small>").append(excerpt(n.get("content"),75)).append("</small></td><td data-label=\"Địa điểm\">").append(e(poi)).append("</td><td><span class=\"tag\">").append(icon("globe")).append(e(n.get("languageName"))).append("</span></td><td><span class=\"tag ").append(Data.bool(n,"visible",true)?"tag-green":"tag-muted").append("\">").append(Data.bool(n,"visible",true)?"Đang hiển thị":"Đã ẩn").append("</span></td><td><div class=\"row-actions\">").append(link("/admin/content?id="+n.get("id"),icon("edit")+"Sửa & MP3","btn btn-light btn-small")).append(link("/place?id="+n.get("poiId")+"&lang="+Http.enc(Data.text(n,"languageCode"))+"&preview=1",icon("audio")+"Nghe thử","btn btn-light btn-small")).append("</div></td></tr>");
        }
        b.append("</tbody></table></div>");
        return layout.adminNav(ss,"contents")+"<div class=\"section-header\"><div><h2>Nội dung thuyết minh</h2><p></p></div>"+link("/admin/content",icon("plus")+"Thêm nội dung","btn")+"</div>"+VisitorView.search("/admin/contents",q,"Tìm bài thuyết minh hoặc địa điểm...")+b;
    }
    public String contentForm(ClientSessionDTO ss,Map<String,Object> v,List<Map<String,Object>> pois,List<Map<String,Object>> langs,Map<String,Object> audio,String error) {
        long id=v.containsKey("id")?Data.id(v,"id"):0;
        String form="<section class=\"panel\"><span class=\"eyebrow\"></span><h2>"+(id==0?"Thêm bài thuyết minh":"Biên tập nội dung")+"</h2>"+(error.isBlank()?"":layout.error(error))+"<form method=\"post\" action=\"/admin/content/save\">"+hidden("csrf",ss.csrf)+hidden("id",id)+"<div class=\"form-grid\">"+select("Địa điểm (POI)","poiId",pois,"poiName",v.getOrDefault("poiId",pois.isEmpty()?0:pois.getFirst().get("id")),id>0)+select("Ngôn ngữ","languageId",langs,"languageName",v.getOrDefault("languageId",langs.isEmpty()?0:langs.getFirst().get("id")),id>0)+"<div class=\"full\">"+input("Tiêu đề","title",v.get("title"),"text","required maxlength=\"200\"")+"</div><div class=\"full\">"+area("Văn bản thuyết minh","content",v.get("content"),10)+"</div></div><label class=\"check-line\"><input name=\"visible\" value=\"true\" type=\"checkbox\" "+(Data.bool(v,"visible",true)?"checked":"")+">Hiển thị cho khách tham quan</label><p class=\"help\">"+(id>0?"Lưu nội dung trước, sau đó tải MP3 tương ứng.":"")+"</p><div class=\"form-actions\"><button class=\"btn\">"+icon("check")+"Lưu nội dung</button>"+link("/admin/contents","Hủy","btn btn-light")+"</div></form></section>";
        // TRANSLATION_CONTROLS
        var translationLanguages = langs.stream()
                .filter(language -> Set.of("vi","en","zh","ko")
                        .contains(Data.text(language,"languageCode")))
                .toList();

        if(!translationLanguages.isEmpty()) {
            Object targetLanguageId = v.get("targetLanguageId");

            if(targetLanguageId == null) {
                targetLanguageId = translationLanguages.getFirst().get("id");

                for(var language : translationLanguages) {
                    if("en".equals(Data.text(language,"languageCode"))) {
                        targetLanguageId = language.get("id");
                        break;
                    }
                }
            }

            String translationControls =
                    "<hr class=\"player-separator\">"
                    + "<h3>Dịch tự động</h3>"
                    + "<p class=\"help\"></p>"
                    + select(
                            "Ngôn ngữ đích",
                            "targetLanguageId",
                            translationLanguages,
                            "languageName",
                            targetLanguageId,
                            false
                    )
                    + "<div class=\"form-actions\">"
                    + "<button class=\"btn btn-light\" type=\"submit\" "
                    + "formaction=\"/admin/content/translate\" "
                    + "formmethod=\"post\">"
                    + icon("globe") + "Dịch tự động"
                    + "</button></div>";

            form = form.replace(
                    "</form></section>",
                    translationControls + "</form></section>"
            );
        } else {
            form = form.replace(
                    "</form></section>",
                    "<p class=\"help\">Chưa có ngôn ngữ phù hợp để dịch.</p>"
                    + "</form></section>"
            );
        }

        String translationNotice = Data.text(v,"translationNotice");

        if(!translationNotice.isBlank()) {
            form = "<section class=\"panel\"><p>"
                    + e(translationNotice)
                    + "</p></section>" + form;
        }
        // AUTO_NARRATION_FORM
        String autoControls =
                "<hr class=\"player-separator\">"
                + "<h3>Tạo trọn bộ thuyết minh</h3>"
                + "<p class=\"help\"></p>"
                + "<label class=\"check-line\">"
                + "<input type=\"checkbox\" name=\"replaceExisting\" "
                + "value=\"true\" "
                + (Data.bool(v,"replaceExisting",false) ? "checked" : "")
                + ">Thay nội dung và tạo lại audio của các bài đã có"
                + "</label>"
                + "<p class=\"help\"></p>"
                + "<div class=\"form-actions\">"
                + "<button class=\"btn\" type=\"submit\" "
                + "formaction=\"/admin/content/auto\" formmethod=\"post\">"
                + icon("globe")
                + "Tạo đủ 4 ngôn ngữ và giọng đọc"
                + "</button></div>";

        form = form.replace(
                "</form></section>",
                autoControls + "</form></section>"
        );
        String upload="<aside class=\"panel\"><div class=\"player-heading\">"+icon("audio")+"<div><h2>Audio thuyết minh</h2><p>MP3 · tối đa 25 MB</p></div></div>";
        if(id==0)upload+="<div class=\"tip\">"+icon("book")+"<span>Lưu bài thuyết minh để có mã nội dung, rồi gắn audio vào đúng bài.</span></div>";
        else {
            if(audio!=null)upload+="<strong>"+e(audio.get("fileName"))+"</strong><p class=\"help\">"+seconds(audio.get("durationSeconds"))+" · Phiên bản "+e(audio.get("versionNumber"))+"</p><audio controls preload=\"metadata\" src=\"/media/audio/"+Data.id(audio,"id")+"?preview=1\"></audio>";
            else upload+="<p>Chưa gắn MP3 cho nội dung này.</p>";
            upload+="<form method=\"post\" enctype=\"multipart/form-data\" action=\"/admin/audio/upload\">"+hidden("csrf",ss.csrf)+hidden("id",id)+"<label class=\"field\"><span>Chọn MP3 từ máy</span><input type=\"file\" name=\"file\" accept=\"audio/mpeg,.mp3\" required></label><p class=\"help\"></p><button class=\"btn\">"+icon("cloud")+(audio==null?"Tải MP3 lên":"Thay audio")+"</button></form><hr class=\"player-separator\">"+link("/place?id="+v.get("poiId")+"&lang="+Http.enc(Data.text(v,"languageCode"))+"&preview=1",icon("audio")+"Nghe thử trang chi tiết","btn btn-light");
        } return layout.adminNav(ss,"contents")+"<div class=\"upload-grid\">"+form+upload+"</aside></div>";
    }
    public String autoProgress(ClientSessionDTO ss, String jobId) {
        Map<String,String> names = Map.of(
                "vi","Tiếng Việt",
                "en","Tiếng Anh",
                "zh","Tiếng Trung",
                "ko","Tiếng Hàn"
        );

        StringBuilder rows = new StringBuilder();

        for(String code : List.of("vi","en","zh","ko")) {
            rows.append("<tr data-auto-language=\"")
                .append(code)
                .append("\"><td>")
                .append(e(names.get(code)))
                .append("</td><td><span class=\"tag\" data-auto-state>")
                .append("Đang chờ</span></td>")
                .append("<td data-auto-message>Đang lấy tiến độ…</td>")
                .append("<td><a class=\"btn btn-light btn-small\" ")
                .append("data-auto-edit hidden>Xem bài</a></td></tr>");
        }

        return layout.adminNav(ss,"contents")
                + "<div class=\"section-header\"><div>"
                + "<h2>Tạo thuyết minh đa ngôn ngữ</h2>"
                + "<p>Theo dõi nội dung và giọng đọc của từng ngôn ngữ.</p>"
                + "</div></div>"
                + "<section class=\"panel\" data-auto-job=\""
                + e(jobId) + "\">"
                + "<p role=\"status\" aria-live=\"polite\" data-auto-note>"
                + "Đang kết nối để lấy tiến độ…</p>"
                + "<div class=\"table-wrap\"><table class=\"data-table\">"
                + "<thead><tr><th>Ngôn ngữ</th><th>Trạng thái</th>"
                + "<th>Chi tiết</th><th>Bài thuyết minh</th></tr></thead>"
                + "<tbody>" + rows + "</tbody></table></div>"
                + "<p class=\"help\">Nếu có phần bị lỗi, mở lại bài tiếng Việt "
                + "và tạo lại với lựa chọn thay nội dung để trống. "
                + "Hệ thống sẽ giữ các bài và audio đã có.</p>"
                + "<div class=\"form-actions\">"
                + link(
                        "/admin/content/auto?jobId=" + Http.enc(jobId),
                        "Tải lại tiến độ","btn btn-light"
                )
                + link(
                        "/admin/contents",
                        "Về danh sách thuyết minh","btn btn-light"
                )
                + "</div></section>"
                + "<script src=\"/assets/auto-narration.js\" defer></script>";
    }
    public String status(List<Map<String,Object>> health) {
        StringBuilder b=new StringBuilder("<div class=\"page-intro\"><div><span class=\"eyebrow\"></span><h1>Trạng thái kết nối</h1></div>"+link("/status","Kiểm tra lại","btn btn-light")+"</div><section class=\"panel\"><div class=\"status-list\">");
        for(var r:health)b.append("<div class=\"status-row\"><div><strong>").append(e(r.get("service"))).append("</strong><small class=\"api-details\">").append(e(r.get("url"))).append("</small></div><span class=\"tag ").append("OK".equals(r.get("status"))?"tag-green":"tag-muted").append("\">").append(e(r.get("status"))).append("</span></div>");
        return b.append("</div><p class=\"help section-space\"></p></section>").toString();
    }

public String verifyOtp(
        ClientSessionDTO ss,
        String error) {

    return "<section class=\"login-grid\" aria-label=\"Xác thực OTP\">"
        + "<div class=\"login-brand\">"
        + "<img src=\"/assets/logo-sgu.png\" alt=\"Logo Trường Đại học Sài Gòn\" width=\"68\" height=\"68\">"
        + "<strong>Trường Đại học Sài Gòn</strong>"
        + "</div>"
        + "<h1>Xác thực OTP</h1>"
        + "<p class=\"login-description\">Nếu email đã đăng ký, mã OTP sẽ được gửi đến hộp thư. Mã có hiệu lực trong 5 phút.</p>"
        + (error == null || error.isBlank() ? "" : layout.error(error))
        + "<form method=\"post\" action=\"/verify-otp\" class=\"login-auth-form\">"
        + hidden("csrf", ss.csrf)
        + input("Mã OTP", "otp", "", "text",
                "required minlength=\"6\" maxlength=\"6\" inputmode=\"numeric\" pattern=\"[0-9]{6}\" autocomplete=\"one-time-code\" placeholder=\"Nhập mã OTP 6 chữ số\"")
        + "<button class=\"btn login-submit\" type=\"submit\">Xác thực OTP</button>"
        + "</form>"
        + "<div style=\"text-align:center; margin-top:16px;\">"
        + link("/forgot-password", "Gửi yêu cầu mới", "")
        + "</div>"
        + "</section>";
}

public String resetPassword(ClientSessionDTO ss, String error) {
    return "<section class=\"login-grid\" aria-label=\"Đặt lại mật khẩu\">"
        + "<div class=\"login-brand\">"
        + "<img src=\"/assets/logo-sgu.png\" alt=\"Logo Trường Đại học Sài Gòn\" width=\"68\" height=\"68\">"
        + "<strong>Trường Đại học Sài Gòn</strong>"
        + "</div>"
        + "<h1>Đặt mật khẩu mới</h1>"
        + "<p class=\"login-description\">Nhập mật khẩu mới cho tài khoản quản trị.</p>"
        + (error == null || error.isBlank() ? "" : layout.error(error))
        + "<form method=\"post\" action=\"/reset-password\" class=\"login-auth-form\">"
        + hidden("csrf", ss.csrf)
        + input("Mật khẩu mới", "newPassword", "", "password",
                "required minlength=\"8\" maxlength=\"72\" autocomplete=\"new-password\" placeholder=\"Nhập mật khẩu mới\"")
        + input("Xác nhận mật khẩu", "confirmPassword", "", "password",
                "required minlength=\"8\" maxlength=\"72\" autocomplete=\"new-password\" placeholder=\"Nhập lại mật khẩu mới\"")
        + "<button class=\"btn login-submit\" type=\"submit\">Đổi mật khẩu</button>"
        + "</form>"
        + "<div style=\"text-align:center; margin-top:16px;\">"
        + link("/login", "Quay lại đăng nhập", "")
        + "</div>"
        + "</section>";
}

}
