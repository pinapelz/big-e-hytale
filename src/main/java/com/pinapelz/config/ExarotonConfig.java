package com.pinapelz.config;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.map.MapCodec;

import java.util.HashMap;
import java.util.Map;

public class ExarotonConfig {

    public static final BuilderCodec<ExarotonConfig> CODEC =
            BuilderCodec.builder(ExarotonConfig.class, ExarotonConfig::new)
                    .append(
                            new KeyedCodec<>("ApiKey", Codec.STRING),
                            (i, v) -> i.apiKey = v,
                            i -> i.apiKey
                    ).add()
                    .append(
                            new KeyedCodec<>(
                                    "Servers",
                                    new MapCodec<>(Codec.STRING, HashMap::new)
                            ),
                            (i, v) -> i.servers = (v == null ? new HashMap<>() : new HashMap<>(v)),
                            i -> i.servers
                    ).add()
                    .append(
                            new KeyedCodec<>("CheckIntervalMinutes", Codec.INTEGER),
                            (i, v) -> i.checkIntervalMinutes = v,
                            i -> i.checkIntervalMinutes
                    ).add()
                    .build();

    public String apiKey = "";
    /** server_name -> server_id */
    public Map<String, String> servers = new HashMap<>();
    /** How often to check servers (in minutes) */
    public int checkIntervalMinutes = 5;

    public ExarotonConfig() {
    }
}
