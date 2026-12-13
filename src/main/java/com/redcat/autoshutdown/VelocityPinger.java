package com.redcat.autoshutdown;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Queries the Velocity proxy using Minecraft's Server List Ping protocol
 * to retrieve the total online player count across the network.
 */
public class VelocityPinger {

    private final AutoShutdownPlugin plugin;

    public VelocityPinger(AutoShutdownPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Connects to the configured Velocity proxy and parses the online player count.
     *
     * @return Current online player count (>= 0), or -1 if the connection or parsing failed
     */
    public int getCurrentPlayerCount() {
        String ip = plugin.getConfig().getString("velocity.ip", "127.0.0.1");
        int port = plugin.getConfig().getInt("velocity.port", 25565);

        try (Socket socket = new Socket()) {
            socket.setSoTimeout(3000);
            socket.connect(new InetSocketAddress(ip, port), 3000);

            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            // 1. Send Handshake packet (State 1 = Status)
            ByteArrayOutputStream handshake = new ByteArrayOutputStream();
            DataOutputStream handshakeOut = new DataOutputStream(handshake);
            handshakeOut.writeByte(0x00); // Packet ID: Handshake
            writeVarInt(handshakeOut, 47); // Protocol Version
            writeString(handshakeOut, ip);
            handshakeOut.writeShort(port);
            writeVarInt(handshakeOut, 1); // Next state: Status

            byte[] handshakeData = handshake.toByteArray();
            writeVarInt(out, handshakeData.length);
            out.write(handshakeData);

            // 2. Send Status Request packet
            out.writeByte(0x01); // Packet length
            out.writeByte(0x00); // Packet ID: Status Request
            out.flush();

            // 3. Read Status Response packet
            readVarInt(in); // Total packet length (unused)
            int packetId = readVarInt(in);
            if (packetId != 0x00) {
                return -1;
            }

            int jsonLen = readVarInt(in);
            byte[] jsonBytes = new byte[jsonLen];
            in.readFully(jsonBytes);
            String json = new String(jsonBytes, StandardCharsets.UTF_8);

            // 4. Parse JSON safely via Gson to extract "players.online"
            JsonObject root = new JsonParser().parse(json).getAsJsonObject();
            if (root.has("players") && root.getAsJsonObject("players").has("online")) {
                return root.getAsJsonObject("players").get("online").getAsInt();
            }
            return 0;
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Writes an integer in Minecraft's VarInt format.
     */
    private void writeVarInt(DataOutputStream out, int value) throws IOException {
        while ((value & -128) != 0) {
            out.writeByte(value & 127 | 128);
            value >>>= 7;
        }
        out.writeByte(value);
    }

    /**
     * Writes a UTF-8 string prefixed with its VarInt byte length.
     */
    private void writeString(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        writeVarInt(out, bytes.length);
        out.write(bytes);
    }

    /**
     * Reads a VarInt-encoded integer from the input stream.
     */
    private int readVarInt(DataInputStream in) throws IOException {
        int result = 0;
        int numRead = 0;
        byte read;
        do {
            read = in.readByte();
            result |= (read & 0x7F) << (numRead++ * 7);
            if (numRead > 5) {
                throw new RuntimeException("VarInt is too big");
            }
        } while ((read & 0x80) == 128);
        return result;
    }
}