package org.example.project.etc;

import com.dkn.jvm.bcommon.CommonKt;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class BrowserUtil {

    public static void main(String[] args) {
        String url = "http://www.google.com";

        open_url(url);
    }

    public static void open_url(String url) {
        /*
        https://stackoverflow.com/questions/5226212/how-to-open-url-in-default-webbrowser-using-java
         */
        if (url == null) {
            return;
        }

        System.out.println("open url: " + url);

        if (Desktop.isDesktopSupported()) {
            CommonKt.log2_debug("step10746 desktop open url: " + url);
            Desktop desktop = Desktop.getDesktop();
            try {
                desktop.browse(new URI(url));
            } catch (IOException | URISyntaxException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        } else {
            CommonKt.log2_debug("step26536 xdg-open open url: " + url);
            Runtime runtime = Runtime.getRuntime();
            try {
                runtime.exec("xdg-open " + url);
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
    }
}