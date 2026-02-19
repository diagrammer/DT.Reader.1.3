package diagrammer.tools.com.reader.config;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


import java.io.InputStream;
import java.util.Properties;

/**
 *
 * @author supershaun
 */
public class DTReaderConfig {
    private static final Properties props = new Properties();

    static {
        try (InputStream is =
                DTReaderConfig.class.getClassLoader()
                             .getResourceAsStream("dt.reader.properties")) {

            if (is == null) {
                throw new RuntimeException("dt.reader not found");
            }
            props.load(is);
            
            System.out.println("Props loaded");
            
            props.forEach((t, u) -> {
                System.out.println(t + ":" + u);
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String get(String key) {
        return props.getProperty(key);
    }

    public static int getInt(String key) {
        return Integer.parseInt(props.getProperty(key));
    }
}
