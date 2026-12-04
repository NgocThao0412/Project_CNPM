package web.view;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import core.Data;
import core.Http;
import core.Settings;
import web.DTO.ClientSessionDTO;
import static web.view.Html.e;
import static web.view.Html.excerpt;
import static web.view.Html.hidden;
import static web.view.Html.icon;
import static web.view.Html.input;
import static web.view.Html.link;
import static web.view.Html.seconds;
/** Server-rendered Java UI shared by iOS Safari, Android Chrome and desktop browsers. */
public final class VisitorView {
    private final Settings s;
    public VisitorView(Settings s) {
        this.s=s;
    }
    public static String picture(Map<String,Object> m) {
        String u=Data.text(m,"imageUrl");
        if(u.startsWith("https://"))return e(u);
        if(!u.isBlank())return "/media/poi/"+Data.id(m,"id");
        return "/assets/campus-"+((Data.id(m,"id")-1)%3)+".svg";
    }
    public static String imageLabel(Map<String,Object> m) {
        return Data.text(m,"imageUrl").isBlank()?"<span class=\"image-label\">Minh họa địa điểm</span>":"";
    } private String cards(List<Map<String,Object>> rows) {
        if(rows.isEmpty())return "<div class=\"empty\"><h3>Chưa có địa điểm phù hợp</h3><p>Thử từ khóa khác hoặc thêm POI trong trang quản trị.</p></div>";
        StringBuilder b=new StringBuilder();
        for(var p:rows) {
            long id=Data.id(p,"id");
            b.append(link("/place?id="+id,"<div class=\"card-image\"><img loading=\"lazy\" src=\""+picture(p)+"\" alt=\""+e(p.get("poiName"))+"\"><span class=\"tag\">"+icon("pin")+e(p.get("poiCode"))+"</span>"+imageLabel(p)+"</div><div class=\"card-body\"><div class=\"region\">"+icon("pin")+e(p.get("areaName"))+"</div><h3>"+e(p.get("poiName"))+"</h3><p>"+excerpt(p.get("description"),114)+"</p><div class=\"card-bottom\"><span>"+icon("audio")+"Khám phá câu chuyện</span><span class=\"go\">"+icon("arrow")+"</span></div></div>","poi-card"));
        }
        return b.toString();
    }
    /** Small shortcuts under the hero. Keep event route IDs dynamic in the controller. */
    private static String homeShortcut(String href,String symbol,String label) {
        return link(href,
            "<span class=\"home-shortcut-icon\">" + icon(symbol) + "</span>"
            + "<strong class=\"home-shortcut-name\">" + e(label) + "</strong>"
            + "<span class=\"home-shortcut-arrow\">" + icon("arrow") + "</span>",
            "home-shortcut");
    }
    public String home(
    List<Map<String,Object>> pois,
    List<Map<String,Object>> langs,
    List<Map<String,Object>> publishedRoutes
) {
    Set<String> visibleRouteCodes = new HashSet<>();

    for (Map<String,Object> route : publishedRoutes) {
        visibleRouteCodes.add(Data.text(route, "routeCode"));
    }
        // The campus is a real background image, not a screenshot with text baked in.
        // Live Java-generated links, buttons, and headings stay accessible on phones.
        String hero = "<section class=\"hero hero--immersive\" aria-labelledby=\"hero-heading\">"
            + "<div class=\"hero-copy\">"
            + "<h1 id=\"hero-heading\">Một khuôn viên.<br><em>Muôn câu chuyện.</em></h1>"
            + "<p>Khám phá Trường Đại học Sài Gòn theo cách của bạn. Chọn địa điểm, "
            + "lắng nghe thuyết minh và bắt đầu một hành trình mới.</p>"
            + "<div class=\"hero-buttons\">"
            + link("/places", "<span class=\"hero-play-symbol\" aria-hidden=\"true\">▶</span>"
                    + "Bắt đầu khám phá " + icon("arrow"), "btn hero-primary")
            + link("/map", icon("map") + "Xem bản đồ", "btn btn-light hero-secondary")
            + "</div></div></section>";
        return hero
            + "<nav class=\"home-shortcuts\" aria-label=\"Các mục đường đi và khám phá\">"
            + (visibleRouteCodes.contains("NHAP_HOC_TRUC_TIEP")
    ? homeShortcut(
        "/event-routes?code=NHAP_HOC_TRUC_TIEP",
        "user",
        "Nhập học trực tiếp"
    ) : "")

+ (visibleRouteCodes.contains("KHAM_SUC_KHOE_DAU_KHOA")
    ? homeShortcut(
        "/event-routes?code=KHAM_SUC_KHOE_DAU_KHOA",
        "check",
        "Khám sức khỏe"
    ) : "")

+ (visibleRouteCodes.contains("SINH_HOAT_DAU_KHOA")
    ? homeShortcut(
        "/event-routes?code=SINH_HOAT_DAU_KHOA",
        "book",
        "Sinh hoạt đầu khóa"
    ) : "")

+ homeShortcut("/event-routes", "map", "Xem thêm lộ trình")
            + "</nav>"
            + "<section class=\"home-location-section\"><div class=\"section-header\"><div>"
            + "<h2>Khám phá địa điểm</h2><p>Tìm hiểu các địa điểm trong khuôn viên Trường Đại học Sài Gòn qua thuyết minh âm thanh.</p>"
            + "</div>" + link("/places", "Tất cả địa điểm " + icon("arrow"), "btn btn-ghost")
            + "</div><div class=\"cards\">" + cards(pois.stream().limit(6).toList()) + "</div></section>";
    }
    public String places(List<Map<String,Object>> pois,String q,String requestedPage) {
        // Phân trang địa điểm: 6 POI mỗi trang.
        String term=q.toLowerCase(Locale.ROOT).trim();
        var shown=pois.stream().filter(m->(Data.text(m,"poiName")+" "+Data.text(m,"poiCode")+" "+Data.text(m,"areaName")).toLowerCase(Locale.ROOT).contains(term)).toList();
        int page=1;
        try { page=Integer.parseInt(requestedPage); } catch(NumberFormatException ignored) { }
        int totalPages=Math.max(1,(shown.size()+5)/6);
        page=Math.max(1,Math.min(page,totalPages));
        int from=(page-1)*6;
        var rows=shown.subList(from,Math.min(from+6,shown.size()));
        StringBuilder pagination=new StringBuilder();
        if(totalPages>1) {
            String base="/places?page=";
            String query=q.isBlank()?"":"&q="+Http.enc(q);
            pagination.append("<nav class=\"places-pagination\" aria-label=\"Phân trang địa điểm\"> ");
            if(page>1) pagination.append("<a class=\"places-page-control\" aria-label=\"Trang tr\u01b0\u1edbc\" href=\"")
                    .append(e(base+(page-1)+query)).append("\">&larr;</a>");
            for(int i=1;i<=totalPages;i++) {
                if(i==1||i==totalPages||Math.abs(i-page)<=2) {
                    if(i==page) pagination.append("<span class=\"places-page-control active\" aria-current=\"page\">").append(i).append("</span>");
                    else pagination.append(link(base+i+query,String.valueOf(i),"places-page-control"));
                } else if(i==2||i==totalPages-1) {
                    pagination.append("<span class=\"places-page-ellipsis\" aria-hidden=\"true\">&hellip;</span>");
                }
            }
            if(page<totalPages) pagination.append("<a class=\"places-page-control\" aria-label=\"Trang sau\" href=\"")
                    .append(e(base+(page+1)+query)).append("\">&rarr;</a>");
            pagination.append("</nav>");
        }
        return "<div class=\"page-intro\"><div><span class=\"eyebrow\"></span><h1>Địa điểm tham quan</h1><p></p></div>"
                +link("/map",icon("map")+"Xem trên bản đồ","btn btn-light")+"</div>"
                +search("/places",q,"Tìm tên địa điểm, mã POI hoặc khu vực...")
                +"<div class=\"count\">"+shown.size()+" địa điểm đang hiển thị</div>"
                +"<div class=\"cards\">"+cards(rows)+"</div>"+pagination;
    }
    public static String search(String action,String q,String placeholder) {
        return "<form class=\"search-bar\" method=\"get\" action=\""+e(action)+"\">"+icon("search")+"<input name=\"q\" aria-label=\"Tìm kiếm\" value=\""+e(q)+"\" placeholder=\""+e(placeholder)+"\"><button class=\"btn\">Tìm kiếm</button></form>";
    }
    public String detail(Map<String,Object> poi,List<Map<String,Object>> languages,Map<String,Object> narration,Map<String,Object> audio,String lang,boolean preview,String audioError) {
        long id=Data.id(poi,"id");
        StringBuilder pills=new StringBuilder("<form class=\"language-pills\" action=\"/place\" method=\"get\">"+hidden("id",id)+(preview?hidden("preview","1"):""));
        for(var l:languages) {
            String code=Data.text(l,"languageCode");
            pills.append("<button type=\"submit\" name=\"audio_lang\" value=\"").append(e(code)).append("\" class=\"").append(code.equals(lang)?"active":"").append("\">").append(code.equals(lang)?icon("check"):icon("globe")).append(e(l.get("languageName"))).append("</button>");
        }
        pills.append("</form>");
        String title=narration==null?"Chưa có bài thuyết minh":Data.text(narration,"title");
        StringBuilder track=new StringBuilder();
        if(audio!=null) {
            track.append("<div class=\"wave\" aria-hidden=\"true\">");
            int[] heights= {
                9,14,20,32,22,40,51,31,19,36,48,26,43,53,33,25,41,29,18,37,46,24,14,26,17,9
            };
            for(int h:heights)track.append("<i style=\"--h:").append(h).append("px\"></i>");
            track.append("</div><div class=\"track-name\">").append(e(title)).append("</div><p class=\"track-meta\">").append(seconds(audio.get("durationSeconds"))).append(" · MP3 · Phiên bản ").append(e(audio.get("versionNumber"))).append("</p><audio controls preload=\"metadata\" src=\"/media/audio/").append(Data.id(audio,"id")).append(preview?"?preview=1":"").append("\" data-visitor-audio=\"1\" data-audio-id=\"").append(Data.id(audio,"id")).append("\" aria-label=\"Nghe thuyết minh\">Trình duyệt của bạn chưa hỗ trợ phát audio.</audio><p class=\"player-note\">Bấm nút phát để nghe. Có thể tạm dừng và kéo thanh thời gian ngay trong ứng dụng.</p>");
        } else {
            track.append("<div class=\"tip\">").append(icon("audio")).append("<span>").append(e(audioError==null||audioError.isBlank()?(narration==null?"Chưa có nội dung bằng ngôn ngữ này. Hãy chọn ngôn ngữ khác.":"Nội dung này chưa được gắn MP3. Quản trị viên có thể tải file trong Nội dung & audio."):audioError)).append("</span></div>");
        } String desc=narration==null?Data.text(poi,"description"):Data.text(narration,"content");
        return "<div class=\"crumb\">"+link("/","Khám phá","")+" / "+link("/places","Địa điểm","")+" / <span>"+e(poi.get("poiName"))+"</span></div>"+(preview?"<div class=\"notice\">Bạn đang nghe thử với quyền quản trị. Không ghi lượt nghe của khách.</div>":"")+"<div class=\"detail-grid\"><div class=\"detail-main\"><div class=\"detail-picture\"><img src=\""+picture(poi)+"\" alt=\""+e(poi.get("poiName"))+"\"><div class=\"picture-caption\"><span class=\"tag\">"+icon("pin")+e(poi.get("areaName"))+"</span><h1>"+e(poi.get("poiName"))+"</h1><p>"+e(poi.get("poiCode"))+" · Saigon Audio Guide</p></div>"+imageLabel(poi)+"</div><article class=\"detail-text\"><h2>"+e(narration==null?"Giới thiệu":title)+"</h2><p>"+e(desc)+"</p>"+link("/map?id="+id,icon("map")+"Xem vị trí & mô phỏng GPS","btn btn-light")+"</article></div><aside class=\"player-card\"><div class=\"player-heading\">"+icon("audio")+"<div><h2>Nghe thuyết minh</h2><p>Câu chuyện được kể theo cách của bạn</p></div></div><div class=\"language-label\">CHỌN NGÔN NGỮ</div>"+pills+track+"<hr class=\"player-separator\"><div class=\"tip\">"+icon("pin")+"<span>Địa điểm được chọn ở chế độ mô phỏng. Không yêu cầu truy cập vị trí của bạn.</span></div>"+"</aside></div>";
    }
    public String map(ClientSessionDTO ss,List<Map<String,Object>> pois,long selected,boolean osm) {
        if(pois.isEmpty())return "<div class=\"empty\"><h1>Chưa có POI trên bản đồ</h1></div>";
        Map<String,Object> active=pois.stream().filter(m->Data.id(m,"id")==selected).findFirst().orElse(pois.getFirst());
        long id=Data.id(active,"id");
        StringBuilder list=new StringBuilder("<div class=\"map-list\">");
        for(int i=0;i<pois.size();i++) {
            var p=pois.get(i);
            list.append(link("/map?id="+Data.id(p,"id")+(osm?"&basemap=osm":""),"<span>"+(i+1)+"</span><div><strong>"+e(p.get("poiName"))+"</strong><small>"+e(p.get("poiCode"))+" · Bán kính "+e(p.get("triggerRadiusM"))+" m</small></div>",Data.id(p,"id")==id?"active":""));
        }
        list.append("</div>");
        // Reuse the same public POI coordinates and activation radii for live GPS.
        // This hidden metadata never contains the visitor's position.
        StringBuilder gpsPois=new StringBuilder("<div id=\"sgu-gps-pois\" hidden>");
        for (var p:pois) {
            gpsPois.append("<span class=\"sgu-gps-poi\" data-id=\"").append(Data.id(p,"id"))
                .append("\" data-name=\"").append(e(p.get("poiName")))
                .append("\" data-lat=\"").append(Data.number(p,"latitude"))
                .append("\" data-lon=\"").append(Data.number(p,"longitude"))
                .append("\" data-radius=\"").append(Data.number(p,"triggerRadiusM"))
                .append("\"></span>");
        }
        gpsPois.append("</div>");
        double lat=Data.number(active,"latitude"),lon=Data.number(active,"longitude");
        String radiusControls = """
            <section class="panel sgu-range-panel" aria-labelledby="sgu-range-heading">
            <h3 id="sgu-range-heading">Tìm POI trong bán kính</h3>
            <p class="help">Chọn địa điểm có sẵn hoặc thêm một điểm tùy chọn. Không cần bật GPS. Điểm tùy chọn không lưu vào cơ sở dữ liệu.</p>

            <label for="sgu-range-select">Chọn POI làm tâm</label>
            <select id="sgu-range-select">
                <option value="">-- Chọn địa điểm --</option>
            </select>

            <div class="sgu-range-radius-wrap">
                <label for="sgu-range-radius">Bán kính quét (m)</label>
                <input
                id="sgu-range-radius"
                type="number"
                min="100"
                max="5000"
                step="100"
                value="1000"
                list="sgu-range-radius-presets"
                />
                <datalist id="sgu-range-radius-presets">
                <option value="200"></option>
                <option value="500"></option>
                <option value="1000"></option>
                </datalist>
                <p class="help">Gợi ý: 200m, 500m, 1000m.</p>
            </div>

            <div class="form-actions">
                <button type="button" class="btn" id="sgu-range-add" aria-pressed="false" disabled>
                Thêm điểm tùy chọn
                </button>
                <button type="button" class="btn btn-light" id="sgu-range-clear" disabled>
                Xóa vòng bán kính
                </button>
            </div>

            <p id="sgu-range-status" class="help" role="status" aria-live="polite">
                Chọn một POI trên bản đồ hoặc trong danh sách.
            </p>
            </section>
            """;
        String drawing;
        
if (osm) {
    String mapKey = System.getenv("MAPTILER_API_KEY");

    if (mapKey == null || mapKey.isBlank()) {
        drawing = "<div class=\"map-error\" role=\"status\">"
                + "Chưa cấu hình MapTiler. Đặt MAPTILER_API_KEY để dùng bản đồ 2D/3D; "
                + "bạn vẫn có thể dùng Sơ đồ tọa độ.</div>";
    } else {
        StringBuilder points = new StringBuilder();

        for (var p : pois) {
            long poiId = Data.id(p, "id");

            points.append("<div class=\"sgu-map-point\"")
                .append(" data-id=\"").append(poiId).append("\"")
                .append(" data-name=\"").append(e(p.get("poiName"))).append("\"")
                .append(" data-lat=\"").append(Data.number(p, "latitude")).append("\"")
                .append(" data-lon=\"").append(Data.number(p, "longitude")).append("\"")
                .append(" data-active=\"").append(poiId == id).append("\"")
                .append("></div>");
        }

        drawing =
            "<link rel=\"stylesheet\" "
            + "href=\"https://cdn.maptiler.com/maptiler-sdk-js/v4.2.0/maptiler-sdk.css\">"
            + "<link rel=\"stylesheet\" href=\"/assets/map-3d.css\">"
            + "<div class=\"sgu-map-stage\">"
            + "<div class=\"sgu-map-mode\" role=\"group\" aria-label=\"Chế độ bản đồ\">"
            + "<button type=\"button\" id=\"sgu-map-2d\" aria-pressed=\"false\">2D</button>"
            + "<button type=\"button\" id=\"sgu-map-3d\" aria-pressed=\"true\">3D</button>"
            + "</div>"
            + "<div id=\"sgu-map-view-status\" class=\"sgu-map-view-status\" role=\"status\" aria-live=\"polite\">Đang tải bản đồ…</div>"
            + "<div id=\"sgu-map\" class=\"sgu-map-canvas\""
            + " data-key=\"" + e(mapKey) + "\""
            + " data-lat=\"" + lat + "\""
            + " data-lon=\"" + lon + "\"></div></div>"
            + "<div id=\"sgu-map-points\" hidden>"
            + points
            + "</div>"
            + "<script defer src=\"https://cdn.maptiler.com/maptiler-sdk-js/v4.2.0/maptiler-sdk.umd.min.js\"></script>"
            + "<script defer src=\"/assets/poi-map.js\"></script>";
    }
} else {
            double minLat=pois.stream().mapToDouble(m->Data.number(m,"latitude")).min().orElse(lat)-.0004,maxLat=pois.stream().mapToDouble(m->Data.number(m,"latitude")).max().orElse(lat)+.0004,minLon=pois.stream().mapToDouble(m->Data.number(m,"longitude")).min().orElse(lon)-.0004,maxLon=pois.stream().mapToDouble(m->Data.number(m,"longitude")).max().orElse(lon)+.0004;
            // Equal POI coordinates must still yield a nonzero diagram scale.
            if(maxLat-minLat<0.00001) { minLat-=0.0004; maxLat+=0.0004; }
            if(maxLon-minLon<0.00001) { minLon-=0.0004; maxLon+=0.0004; }
            // Match horizontal and vertical ground-distance scales for the SVG radius.
            double cosLat = Math.max(0.01, Math.cos(Math.toRadians(lat)));
            double scale = Math.max((maxLat-minLat)/290.0, (maxLon-minLon)*cosLat/620.0);
            double midLat = (minLat+maxLat)/2.0, midLon = (minLon+maxLon)/2.0;
            minLat = midLat-scale*145.0; maxLat = midLat+scale*145.0;
            minLon = midLon-scale*310.0/cosLat; maxLon = midLon+scale*310.0/cosLat;
            StringBuilder svg=new StringBuilder("<svg id=\"sgu-coordinate-diagram\" data-min-lat=\""+minLat+"\" data-max-lat=\""+maxLat+"\" data-min-lon=\""+minLon+"\" data-max-lon=\""+maxLon+"\" viewBox=\"0 0 760 460\" xmlns=\"http://www.w3.org/2000/svg\" role=\"img\" aria-label=\"Sơ đồ tọa độ POI. Bấm từng điểm để mô phỏng.\"><defs><pattern id=\"grid\" width=\"48\" height=\"48\" patternUnits=\"userSpaceOnUse\"><path d=\"M48 0H0V48\" fill=\"none\" stroke=\"#c5dcea\" stroke-width=\"1\"/></pattern></defs><rect width=\"760\" height=\"460\" fill=\"url(#grid)\"/><rect x=\"25\" y=\"22\" width=\"225\" height=\"48\" rx=\"13\" fill=\"white\"/><text x=\"42\" y=\"51\" font-size=\"12\" font-family=\"Arial\" fill=\"#2c628b\">Sơ đồ tọa độ · Mô phỏng</text>");
            for(var p:pois) {
                double x=70+(Data.number(p,"longitude")-minLon)/(maxLon-minLon)*620,y=390-(Data.number(p,"latitude")-minLat)/(maxLat-minLat)*290;
                String px=String.format(Locale.ROOT,"%.2f",x),py=String.format(Locale.ROOT,"%.2f",y);
                boolean on=Data.id(p,"id")==id;
                svg.append("<a href=\"/map?id=").append(Data.id(p,"id")).append("\"><title>").append(e(p.get("poiName"))).append("</title>");
                if(on)svg.append("<circle data-selection-halo=\"true\" cx=\"").append(px).append("\" cy=\"").append(py).append("\" r=\"33\" fill=\"#149aea22\"/>");
                svg.append("<circle class=\"map-pin ").append(on?"active":"").append("\" cx=\"").append(px).append("\" cy=\"").append(py).append("\" r=\"14\"/><text class=\"map-label\" text-anchor=\"middle\" x=\"").append(px).append("\" y=\"").append(String.format(Locale.ROOT,"%.2f",y+35)).append("\">").append(e(p.get("poiName"))).append("</text></a>");
            }
            drawing=svg.append("<g id=\"sgu-gps-layer\" pointer-events=\"none\"></g></svg>").toString();
        } return "<link rel=\"stylesheet\" href=\"/assets/app.css?v=radius-2\"><div class=\"page-intro\"><div><span class=\"eyebrow\"></span><h1>Bản đồ khám phá</h1><p></p></div>"+link("/map?id="+id+(osm?"":"&basemap=osm"),icon("map")+(osm?"Sơ đồ tọa độ":"Bản đồ OpenStreetMap"),"btn btn-light")+"</div><div class=\"map-grid\"><div>"+radiusControls+"<div class=\"map-board\">"+drawing+"<div class=\"map-legend\"><span>"+(osm?"© OpenStreetMap contributors":"Sơ đồ tọa độ, không phải bản đồ đường đi")+"</span><span>"+e(lat)+", "+e(lon)+"</span></div></div>"
            + "<section id=\"sgu-poi-radius-result\" class=\"panel sgu-poi-radius-result\" aria-live=\"polite\" hidden></section>"
            + gpsPois
            + "<section class=\"panel sgu-gps-panel\" aria-labelledby=\"sgu-gps-heading\">"
            + "<h3 id=\"sgu-gps-heading\">Định vị GPS thực tế</h3>"
            + "<div class=\"sgu-gps-actions\"><button type=\"button\" id=\"sgu-gps-start\" class=\"btn\">Bật GPS thực tế</button>"
            + "<button type=\"button\" id=\"sgu-gps-center\" class=\"btn btn-light\" disabled>Vị trí của tôi</button>"
            + "<button type=\"button\" id=\"sgu-gps-stop\" class=\"btn btn-light\" disabled>Dừng GPS</button></div>"
            + "<p id=\"sgu-gps-status\" class=\"sgu-gps-status\" role=\"status\" aria-live=\"polite\">Chưa bật GPS. Chạm nút để yêu cầu quyền định vị.</p>"
            + "<p id=\"sgu-gps-coordinates\" class=\"sgu-gps-info\" hidden></p>"
            + "<div id=\"sgu-gps-nearest\" class=\"sgu-gps-nearest\" hidden><p id=\"sgu-gps-nearest-text\"></p>"
            + "<a id=\"sgu-gps-nearest-link\" class=\"btn btn-light btn-small\" href=\"/places\" hidden>Xem POI gần nhất</a></div>"
            + "<div class=\"sgu-gps-auto\">"
            + "<p id=\"sgu-auto-audio-status\" role=\"status\" "
            + "aria-live=\"polite\">Đang chờ GPS nhận diện POI.</p>"
            + "<audio id=\"sgu-auto-audio-player\" controls "
            + "preload=\"none\" data-visitor-audio=\"1\" hidden></audio>"
            + "</div>"
            + "</section><script defer src=\"/assets/visitor-gps.js?v=radius-2\"></script>"

            + "<section class=\"panel\"><h3>Mô phỏng GPS bằng tọa độ</h3><p class=\"help\"></p><form method=\"post\" action=\"/simulate\">"+hidden("csrf",ss.csrf)+"<div class=\"form-grid\">"+input("Vĩ độ","latitude",lat,"number","required min=\"-90\" max=\"90\" step=\"0.0000001\"")+input("Kinh độ","longitude",lon,"number","required min=\"-180\" max=\"180\" step=\"0.0000001\"")+"</div><div class=\"form-actions\"><button class=\"btn\">"+icon("pin")+"Tìm POI phù hợp</button></div></form></section></div><aside class=\"panel\"><h2>Chọn điểm dừng</h2><p class=\"help\">"+pois.size()+" địa điểm trong danh sách</p>"+list+"<div class=\"tip\">"+icon("pin")+"<span>Đang mô phỏng tại <strong>"+e(active.get("poiName"))+"</strong>.</span></div><div class=\"form-actions\">"+link("/place?id="+id,icon("audio")+"Nghe thuyết minh","btn")+"</div></aside></div>";
    }
}
