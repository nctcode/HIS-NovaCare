import { useEffect, useRef } from 'react';
import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';
import { getToken } from '../utils/tokenUtils';

/**
 * Custom hook to connect to real-time STOMP message broker for Queue updates.
 * 
 * @param {number|string} doctorId - ID of the doctor room to subscribe to
 * @param {function} onMessageReceived - Callback triggered when queue state updates
 */
export const useQueueWebSocket = (doctorId, onMessageReceived) => {
  const stompClientRef = useRef(null);

  useEffect(() => {
    if (!doctorId) return;

    // Resolve base path for WebSocket endpoint (e.g. via gateway /ws-queue)
    // Using relative path to match current hosting (Vite dev proxy or Docker container)
    const socket = new SockJS('/ws-queue');
    const token = getToken();

    const client = new Client({
      webSocketFactory: () => socket,
      connectHeaders: token ? { Authorization: `Bearer ${token}` } : {},
      debug: (str) => {
        console.log('[WebSocket STOMP]', str);
      },
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });

    client.onConnect = (frame) => {
      console.log('[WebSocket Connected]', frame);
      
      // Subscribe to doctor queue channel
      client.subscribe(`/topic/queue/${doctorId}`, (message) => {
        if (message.body) {
          try {
            const parsed = JSON.parse(message.body);
            onMessageReceived(parsed);
          } catch (e) {
            console.error('Failed to parse queue websocket message payload:', e);
          }
        }
      });
    };

    client.onStompError = (frame) => {
      console.error('[WebSocket STOMP Error]', frame.headers['message']);
      console.error('[WebSocket Details]', frame.body);
    };

    client.onDisconnect = () => {
      console.log('[WebSocket Disconnected]');
    };

    client.activate();
    stompClientRef.current = client;

    return () => {
      if (stompClientRef.current) {
        stompClientRef.current.deactivate();
        console.log('[WebSocket Cleanup] Deactivated client for doctor', doctorId);
      }
    };
  }, [doctorId, onMessageReceived]);

  return stompClientRef.current;
};

export default useQueueWebSocket;
