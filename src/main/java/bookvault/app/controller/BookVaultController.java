package bookvault.app.controller;

import bookvault.app.model.ApiException;
import bookvault.app.model.Book;
import bookvault.app.service.*;
import bookvault.app.util.*;
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class BookVaultController implements HttpHandler {
    private final CatalogService catalog;
    private final AccountService accounts;
    private static final Set<String> PAGES = Set.of(
        "/index.html", "/register.html", "/login.html", "/books.html",
        "/book-details.html", "/profile.html", "/alerts.html"
    );
    private static final Set<String> SCRIPTS = Set.of(
        "/js/common.js", "/js/register.js", "/js/login.js", "/js/books.js",
        "/js/book-details.js", "/js/profile.js", "/js/alerts.js"
    );

    public BookVaultController(CatalogService catalog,AccountService accounts) {
        this.catalog=catalog; this.accounts=accounts;
    }

    @Override public void handle(HttpExchange exchange) throws IOException {
        try {
            route(exchange);
        } catch (ApiException e) {
            json(exchange,e.status(),Map.of("code",e.status(),"message",e.getMessage()));
        } catch (IllegalArgumentException e) {
            json(exchange,400,Map.of("code",400,"message","Invalid request: "+e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            json(exchange,500,Map.of("code",500,"message","Internal server error"));
        } finally { exchange.close(); }
    }

    private void route(HttpExchange e) throws IOException {
        String path=e.getRequestURI().getPath();
        String method=e.getRequestMethod();
        boolean get=method.equals("GET");
        if (get && path.equals("/")) {
            send(e,200,"text/html; charset=utf-8",Resources.read("/web/index.html")); return;
        }
        if (get && PAGES.contains(path)) {
            send(e,200,"text/html; charset=utf-8",Resources.read("/web"+path)); return;
        }
        if (get && Set.of("/login","/register","/books","/profile","/alerts").contains(path)) {
            String query=e.getRequestURI().getRawQuery();
            redirect(e,path+".html"+(query==null?"":"?"+query)); return;
        }
        if (get && path.startsWith("/books/")) {
            String isbn=path.substring("/books/".length());
            redirect(e,"/book-details.html?isbn="+java.net.URLEncoder.encode(isbn,StandardCharsets.UTF_8)); return;
        }
        if (get && SCRIPTS.contains(path)) {
            send(e,200,"text/javascript; charset=utf-8",Resources.read("/web"+path)); return;
        }
        if (get && path.equals("/css/style.css")) {
            send(e,200,"text/css; charset=utf-8",Resources.read("/web/css/style.css")); return;
        }
        if (get && path.equals("/health")) { json(e,200,Map.of("status","UP")); return; }
        if (get && path.equals("/BookStore/v1/Books")) {
            json(e,200,Map.of("books",catalog.search(query(e,"keyword")).stream().map(Book::toJson).toList())); return;
        }
        if (get && path.equals("/BookStore/v1/Book")) { json(e,200,catalog.find(query(e,"ISBN")).toJson()); return; }
        if (method.equals("POST") && (path.equals("/Account/v1/User") || path.equals("/Account/v1/GenerateToken"))) {
            Map<String,Object> input=body(e);
            String name=Json.string(input,"userName"), password=Json.string(input,"password");
            if(path.endsWith("/User")) json(e,201,accounts.register(name,password));
            else json(e,200,accounts.login(name,password));
            return;
        }
        String auth=e.getRequestHeaders().getFirst("Authorization");
        if (get && path.startsWith("/Account/v1/User/")) {
            json(e,200,accounts.getProfile(auth,path.substring("/Account/v1/User/".length()))); return;
        }
        if(method.equals("POST") && path.equals("/BookStore/v1/Books")) {
            Map<String,Object> input=body(e);
            String id=Json.string(input,"userId");
            List<String> isbns=Json.array(input.get("collectionOfIsbns")).stream()
                .map(value -> Json.string(Json.object(value),"isbn")).toList();
            json(e,201,accounts.add(auth,id,isbns)); return;
        }
        if(method.equals("DELETE") && path.equals("/BookStore/v1/Book")) {
            Map<String,Object> input=body(e);
            json(e,200,accounts.remove(auth,Json.string(input,"userId"),Json.string(input,"isbn"))); return;
        }
        throw new ApiException(404,"Route not found");
    }

    private static void redirect(HttpExchange e,String path) throws IOException {
        e.getResponseHeaders().set("Location",path);
        e.sendResponseHeaders(302,-1);
    }

    private static Map<String,Object> body(HttpExchange e) throws IOException {
        byte[] data=e.getRequestBody().readNBytes(100001);
        if(data.length>100000) throw new ApiException(413,"Request too large");
        return Json.object(Json.parse(new String(data,StandardCharsets.UTF_8)));
    }

    private static String query(HttpExchange e,String key) {
        String raw=e.getRequestURI().getRawQuery();
        if(raw==null) return "";
        for(String pair:raw.split("&")) {
            String[] p=pair.split("=",2);
            if(URLDecoder.decode(p[0],StandardCharsets.UTF_8).equals(key))
                return p.length==2?URLDecoder.decode(p[1],StandardCharsets.UTF_8):"";
        }
        return "";
    }

    private static void json(HttpExchange e,int status,Object value) throws IOException {
        send(e,status,"application/json; charset=utf-8",Json.write(value).getBytes(StandardCharsets.UTF_8));
    }

    private static void send(HttpExchange e,int status,String type,byte[] data) throws IOException {
        e.getResponseHeaders().set("Content-Type",type);
        e.getResponseHeaders().set("Cache-Control","no-store");
        e.getResponseHeaders().set("X-Content-Type-Options","nosniff");
        e.sendResponseHeaders(status,data.length);
        e.getResponseBody().write(data);
    }
}
