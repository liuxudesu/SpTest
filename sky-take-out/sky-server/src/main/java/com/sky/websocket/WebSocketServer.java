package com.sky.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 管理端 WebSocket 服务
 * 访问路径：ws://localhost:808/ws/{sid}
 */
@Component
@Slf4j
@ServerEndpoint("/ws/{sid}")
public class WebSocketServer {

    /**
     * 保存所有在线客户端会话。
     * 静态是因为 @ServerEndpoint 实例由 WebSocket 容器管理，
     * 业务类需要通过注入对象调用这里的静态数据。
     */
    private static final Map<String, Session> SESSION_MAP = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("sid") String sid) {
        SESSION_MAP.put(sid, session);
        log.info("WebSocket 连接建立：sid={}，当前在线数={}", sid, SESSION_MAP.size());
    }

    @OnMessage
    public void onMessage(String message, @PathParam("sid") String sid) {
        log.info("收到 WebSocket 消息：sid={}，message={}", sid, message);
    }

    @OnClose
    public void onClose(@PathParam("sid") String sid) {
        SESSION_MAP.remove(sid);
        log.info("WebSocket 连接关闭：sid={}，当前在线数={}", sid, SESSION_MAP.size());
    }

    @OnError
    public void onError(Session session, @PathParam("sid") String sid, Throwable error) {
        log.error("WebSocket 连接异常：sid={}", sid, error);
        SESSION_MAP.remove(sid);
    }

    /**
     * 向所有在线管理端客户端广播消息
     */
    public void sendToAllClient(String message) {
        if (SESSION_MAP.isEmpty()) {
            log.warn("当前没有在线管理端，消息未发送：{}", message);
            return;
        }

        // 先复制会话条目，避免遍历期间有连接关闭导致并发修改异常
        List<Map.Entry<String, Session>> sessions =
                new ArrayList<>(SESSION_MAP.entrySet());
        for (Map.Entry<String, Session> entry : sessions) {
            String sid = entry.getKey();
            Session session = entry.getValue();
            if (!session.isOpen()) {
                SESSION_MAP.remove(sid);
                continue;
            }
            try {
                session.getBasicRemote().sendText(message);
            } catch (Exception e) {
                log.error("WebSocket 消息发送失败，sid={}", sid, e);
                SESSION_MAP.remove(sid, session);
            }
        }
    }
}
