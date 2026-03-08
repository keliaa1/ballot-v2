package org.example.ballote.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/ws/voting/{orgId}")
public class VotingWebSocketEndpoint {

    // Store sessions by orgId
    private static final ConcurrentHashMap<String, Set<Session>> orgSessions = new ConcurrentHashMap<>();
    private static final Gson gson = new Gson();

    @OnOpen
    public void onOpen(Session session, @PathParam("orgId") String orgId) {
        orgSessions.computeIfAbsent(orgId, k -> Collections.synchronizedSet(new HashSet<>())).add(session);
        System.out.println("New WebSocket connection for orgId: " + orgId + ", session: " + session.getId());
    }

    @OnMessage
    public void onMessage(String message, Session session, @PathParam("orgId") String orgId) {
        try {
            JsonObject json = gson.fromJson(message, JsonObject.class);
            if (json.has("action") && "RELEASE_RESULTS".equals(json.get("action").getAsString())) {
                // Broadcast RELEASE_RESULTS to all clients in the org
                JsonObject response = new JsonObject();
                response.addProperty("type", "RESULTS_RELEASED");
                response.addProperty("eventId", json.get("eventId").getAsNumber());
                response.addProperty("title", json.get("title").getAsString());
                broadcastToOrg(orgId, response.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @OnClose
    public void onClose(Session session, @PathParam("orgId") String orgId) {
        Set<Session> sessions = orgSessions.get(orgId);
        if (sessions != null) {
            sessions.remove(session);
        }
        System.out.println("WebSocket closed for orgId: " + orgId + ", session: " + session.getId());
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("WebSocket error on session " + session.getId() + ": " + throwable.getMessage());
    }

    public static void broadcastVoteUpdate(String orgId, Long candidateId, Long newCount) {
        JsonObject response = new JsonObject();
        response.addProperty("type", "VOTE_UPDATE");
        response.addProperty("candidateId", candidateId);
        response.addProperty("count", newCount);
        broadcastToOrg(orgId, response.toString());
    }

    private static void broadcastToOrg(String orgId, String message) {
        Set<Session> sessions = orgSessions.get(orgId);
        if (sessions != null) {
            synchronized (sessions) {
                for (Session s : sessions) {
                    if (s.isOpen()) {
                        try {
                            s.getBasicRemote().sendText(message);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
    }
}
