import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

class PortfolioServer {

    // ====== Simple Data Model ======
    static class Profile {
        final String name;
        final String title;
        final String about;
        final List<String> emails;
        final String phone;
        final String location;
        final String linkedin;
        final String photoUrl;
        Profile(String name, String title, String about, List<String> emails, String phone, String location, String linkedin, String photoUrl) {
            this.name = name; this.title = title; this.about = about; this.emails = emails; this.phone = phone; this.location = location; this.linkedin = linkedin; this.photoUrl = "///C:/Users/AT/OneDrive/Desktop/Marwan/photo.jpg";
        }
    }

    static class EducationItem {
        final String provider;
        final String course;
        final String period;
        final String summary;
        EducationItem(String provider, String course, String period, String summary) {
            this.provider = provider; this.course = course; this.period = period; this.summary = summary;
        }
    }

    static class TimelineItem {
        final String year;
        final List<String> bullets;
        TimelineItem(String year, List<String> bullets) { this.year = year; this.bullets = bullets; }
    }

    static class Skill {
        final String name;
        Skill(String name) { this.name = name; }
    }

    static class Testimonial {
        final String quote; final String author;
        Testimonial(String quote, String author) { this.quote = quote; this.author = author; }
    }

    static class Project {
        final String title; final String description; final String url; final String tech;
        Project(String title, String description, String url, String tech) {
            this.title = title; this.description = description; this.url = url; this.tech = tech;
        }
        Map<String,String> toMap(){
            Map<String,String> m=new LinkedHashMap<String,String>();
            m.put("title", title); m.put("description", description); m.put("url", url); m.put("tech", tech); return m;
        }
    }

    // ====== Seed Data (edit as you like) ======
    private static Profile PROFILE;
    private static final List<EducationItem> EDUCATION = new ArrayList<EducationItem>();
    private static final List<TimelineItem> TIMELINE = new ArrayList<TimelineItem>();
    private static final List<Skill> SKILLS = new ArrayList<Skill>();
    private static final List<Testimonial> TESTIMONIALS = new ArrayList<Testimonial>();
    private static final List<Project> PROJECTS = new ArrayList<Project>();

    public static void main(String[] args) throws Exception {
        seedDataFromPdfLook();

        int port = 2025;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", exchange -> respondHtml(exchange, htmlIndex()));
        server.createContext("/assets/style.css", exchange -> respondCss(exchange, baseCss()));
        server.createContext("/data", PortfolioServer::handleData);
        server.createContext("/assets/profile.jpg", ex -> {
            byte[] img = java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("profile.jpg"));
            respond(ex, 200, "image/jpeg", img);
        });
        server.createContext("/health", exchange -> respondText(exchange, 200, "OK"));

        server.setExecutor(null);
        System.out.println("Dynamic Portfolio running on http://localhost:" + port );
        server.start();
    }

    private static void seedDataFromPdfLook() {
        PROFILE = new Profile(
                "Marwan Ahmed",
                "Software Tester",
                "I'm Marwan Ahmed, 18 years old. I work as a software tester and study electrical engineering at Bani Suef University. I hope to become a professional engineer and programmer.",
                Arrays.asList("marwanahmedhelmy95@gmail.com", "marwanahmed1301007@gmail.com"),
                "+201064860062",
                "Bani Suef – Egypt",
                "https://www.linkedin.com/in/marwan-ahmed-helmy-365846375",
                "/assets/profile.jpg"
        );

        EDUCATION.add(new EducationItem(
                "Udacity – DESI Initiative",
                "Python Course",
                "2023–2024",
                "Studied the basics of Python, completed assignments, and a final project."
        ));
        EDUCATION.add(new EducationItem(
                "Udacity – DESI Initiative",
                "HTML Course",
                "2023–2024",
                "Learned web fundamentals and how to develop simple pages."
        ));

        TIMELINE.add(new TimelineItem("2023", Arrays.asList(
                "Studied Python and HTML at Udacity and did small assignments.",
                "Built the first Python project and earned a certificate from Udacity and DESI Initiative.",
                "Joined DEPI Initiative and studied Java testing and freelancing skills."
        )));
        TIMELINE.add(new TimelineItem("2024-2025", Arrays.asList(
                "Continued developing projects and deepened understanding of web and testing."
        )));

        SKILLS.add(new Skill("Native on Arabic"));
        SKILLS.add(new Skill("Intermediate on English"));
        SKILLS.add(new Skill("Problem Solving"));
        SKILLS.add(new Skill("Leadership"));

        TESTIMONIALS.add(new Testimonial(
                "Working with Marwan was a game-changer for our project. Their attention to detail, ability to think like an end-user, and dedication to finding even the smallest bugs ensured we launched a flawless product. They also provided valuable UX insights.",
                "John William"
        ));
        TESTIMONIALS.add(new Testimonial(
                "I've collaborated with many QA professionals, but Marwan stands out for a proactive approach and clear communication. Critical issues were caught early, saving time and resources.",
                "Mark"
        ));
    }

    // ====== HTTP helpers ======
    private static void respondHtml(HttpExchange ex, String html) throws IOException {
        respond(ex, 200, "text/html; charset=utf-8", html.getBytes(StandardCharsets.UTF_8));
    }
    private static void respondCss(HttpExchange ex, String css) throws IOException {
        respond(ex, 200, "text/css; charset=utf-8", css.getBytes(StandardCharsets.UTF_8));
    }
    private static void respondJson(HttpExchange ex, String json) throws IOException {
        respond(ex, 200, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }
    private static void respondText(HttpExchange ex, int code, String text) throws IOException {
        respond(ex, code, "text/plain; charset=utf-8", text.getBytes(StandardCharsets.UTF_8));
    }
    private static void respond(HttpExchange ex, int code, String contentType, byte[] bytes) throws IOException {
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private static String esc(String s){
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n","\\n").replace("\r","\\r");
    }

    private static String toJson() {
        String emailsJson = PROFILE.emails.stream()
                .map(e -> "\"" + esc(e) + "\"")
                .collect(Collectors.joining(","));

        return "{" +
                "\"profile\":{" +
                "\"name\":\"" + esc(PROFILE.name) + "\"," +
                "\"title\":\"" + esc(PROFILE.title) + "\"," +
                "\"about\":\"" + esc(PROFILE.about) + "\"," +
                "\"emails\":[" + emailsJson + "]," +
                "\"phone\":\"" + esc(PROFILE.phone) + "\"," +
                "\"location\":\"" + esc(PROFILE.location) + "\"," +
                "\"linkedin\":\"" + esc(PROFILE.linkedin) + "\"," +
                "\"photoUrl\":\"" + esc(PROFILE.photoUrl) + "\"" +
                "}}";
    }

    private static void handleData(HttpExchange ex) throws IOException {
        respondJson(ex, toJson());
    }

    // ====== Page & Styles ======
    private static String htmlIndex() {
        String emailLinks = PROFILE.emails.stream()
                .map(email -> "<a href='mailto:" + email + "'>" + email + "</a>")
                .collect(Collectors.joining(", "));

        return "<!doctype html>\n<html lang='en'>\n<head>\n<meta charset='utf-8' />\n<meta name='viewport' content='width=device-width, initial-scale=1' />\n<title>Portfolio — Dynamic</title>\n<link rel='stylesheet' href='/assets/style.css' />\n</head>\n<body>\n<header class='container header'>\n  <div class='profile-photo'><img src='"+PROFILE.photoUrl+"' alt='Profile' /></div>\n  <div>\n    <h1 id='name'>"+PROFILE.name+"</h1>\n    <p id='title' class='subtitle'>"+PROFILE.title+"</p>\n    <p><a href='"+PROFILE.linkedin+"' target='_blank'>LinkedIn</a></p>\n  </div>\n</header>\n<main class='container grid-main'>\n  <section class='card about'><h2>About me</h2><p>"+PROFILE.about+"</p></section>\n  <section class='card education'><h2>Educational Background</h2><ul>"+EDUCATION.stream().map(e->"<li><strong>"+e.course+"</strong> — "+e.provider+" ("+e.period+")<br>"+e.summary+"</li>").collect(Collectors.joining())+"</ul></section>\n  <section class='card timeline'><h2>Steps on Programming</h2><ul>"+TIMELINE.stream().map(t->"<li><strong>"+t.year+"</strong><ul>"+t.bullets.stream().map(b->"<li>"+b+"</li>").collect(Collectors.joining())+"</ul></li>").collect(Collectors.joining())+"</ul></section>\n  <section class='card skills'><h2>Personal Skills</h2><ul>"+SKILLS.stream().map(s->"<li>"+s.name).collect(Collectors.joining())+"</ul></section>\n  <section class='card testimonials'><h2>Testimonials</h2>"+TESTIMONIALS.stream().map(t->"<blockquote>"+t.quote+"<footer>— "+t.author+"</footer></blockquote>").collect(Collectors.joining())+"</section>\n  <section class='card contact'><h2>Let's Work Together</h2><p>Email: "+emailLinks+"<br>Phone: "+PROFILE.phone+"<br>Location: "+PROFILE.location+"</p></section>\n</main>\n</body></html>";
    }

    private static String baseCss() {
        return "body {margin:0;background:#0e0d0b;color:#f3eee7;font-family:sans-serif;}" +
                "a {color:#f3eee7;}" +
                ".container {max-width:900px;margin:0 auto;padding:24px;}" +
                ".header {display:flex;gap:20px;align-items:center;}" +
                ".profile-photo img {width:120px;height:120px;border-radius:50%;object-fit:cover;border:3px solid #8b6f47;}" +
                ".card {background:#141311;border:1px solid #262421;border-radius:18px;padding:20px;margin-bottom:20px;}" +
                ".subtitle {color:#e8e0d4;}";
    }
}