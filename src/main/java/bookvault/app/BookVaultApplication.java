package bookvault.app;

import bookvault.app.controller.BookVaultController;
import bookvault.app.service.*;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public final class BookVaultApplication {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getProperty("bookvault.port",
            System.getenv().getOrDefault("BOOKVAULT_PORT","8000")));
        CatalogService catalog = new CatalogService();
        AccountService accounts = new AccountService(catalog,new TokenService());
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1",port),0);
        server.createContext("/",new BookVaultController(catalog,accounts));
        var executor = Executors.newFixedThreadPool(20);
        server.setExecutor(executor);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop(1);
            executor.shutdownNow();
        }));
        server.start();
        System.out.println("BookVault is running at http://127.0.0.1:"+server.getAddress().getPort());
        System.out.println("Demo login: student / Student@123");
    }
}
