package com.femzyk;

/**
 * Launcher — plain non-JavaFX entry point.
 *
 * When the fat JAR is launched with "java -jar femzyk-1.0.0.jar",
 * the JVM looks for Main-Class in MANIFEST.MF. If that class directly
 * extends javafx.application.Application, Java 11+ refuses to load it
 * without the JavaFX module path — even if JavaFX JARs are on the classpath.
 *
 * The fix: point MANIFEST Main-Class to this plain class, which then
 * calls EmployeeApp.main(). By the time JavaFX loads, it is already on
 * the classpath from the shaded JAR, so it works.
 */
public class Launcher {
    public static void main(String[] args) {
        EmployeeApp.main(args);
    }
}
