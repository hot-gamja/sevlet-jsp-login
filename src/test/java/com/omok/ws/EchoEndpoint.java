package com.omok.ws;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;

@ServerEndpoint("/ws/echo")
public class EchoEndpoint {

    @OnOpen
    public void onOpen(Session session) {
        System.out.println("[WS] OPEN id=" + session.getId());
    }

    @OnMessage
    public void onMessage(Session session, String msg) {
        System.out.println("[WS] RECV id=" + session.getId() + " msg=" + msg);

        // 받은 그대로 다시 보내기(Echo)
        try {
            session.getBasicRemote().sendText("echo: " + msg);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @OnClose
    public void onClose(Session session, CloseReason reason) {
        System.out.println("[WS] CLOSE id=" + session.getId() + " reason=" + reason);
    }

    @OnError
    public void onError(Session session, Throwable t) {
        System.out.println("[WS] ERROR id=" + (session != null ? session.getId() : "null"));
        t.printStackTrace();
    }
}
