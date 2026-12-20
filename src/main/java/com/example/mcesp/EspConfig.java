package com.example.mcesp;

import java.io.*;
import java.util.Properties;

public final class EspConfig
{
    private static final File FILE = new File("config/example_esp.properties");

    public static boolean espEnabled     = true;
    public static boolean tracersEnabled = false;
    public static boolean xrayEnabled    = false;
    public static boolean aimBotEnabled  = false;
    public static float espRange         = 128.0f;
    public static float tracerRange      = 256.0f;

    private EspConfig() {}

    public static void load()
    {
        if (!FILE.exists())
        {
            save();
            return;
        }
        try (InputStream in = new FileInputStream(FILE))
        {
            Properties p = new Properties();
            p.load(in);
            espEnabled     = Boolean.parseBoolean(p.getProperty("espEnabled", "true"));
            tracersEnabled = Boolean.parseBoolean(p.getProperty("tracersEnabled", "false"));
            xrayEnabled    = Boolean.parseBoolean(p.getProperty("xrayEnabled", "false"));
            aimBotEnabled  = Boolean.parseBoolean(p.getProperty("aimBotEnabled", "false"));
            espRange       = Float.parseFloat(p.getProperty("espRange", "128"));
            tracerRange    = Float.parseFloat(p.getProperty("tracerRange", "256"));
        }
        catch (IOException e)
        {
            EspMod.LOGGER.warn("Failed to load config", e);
        }
    }

    public static void save()
    {
        try
        {
            FILE.getParentFile().mkdirs();
            try (OutputStream out = new FileOutputStream(FILE))
            {
                Properties p = new Properties();
                p.setProperty("espEnabled", String.valueOf(espEnabled));
                p.setProperty("tracersEnabled", String.valueOf(tracersEnabled));
                p.setProperty("xrayEnabled", String.valueOf(xrayEnabled));
                p.setProperty("aimBotEnabled", String.valueOf(aimBotEnabled));
                p.setProperty("espRange", String.valueOf(espRange));
                p.setProperty("tracerRange", String.valueOf(tracerRange));
                p.store(out, "Example ESP config");
            }
        }
        catch (IOException e)
        {
            EspMod.LOGGER.warn("Failed to save config", e);
        }
    }
}
