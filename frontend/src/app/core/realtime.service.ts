import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Client } from '@stomp/stompjs';
import { environment } from '../../environments/environment';
import { WsEvent } from './models';

@Injectable({ providedIn: 'root' })
export class RealtimeService {
  watchProject(projectId: number): Observable<WsEvent> {
    return new Observable<WsEvent>((observer) => {
      const wsUrl = environment.wsUrl.replace(/^http/, 'ws').replace(/^https/, 'wss') + '/websocket';

      const client = new Client({
        brokerURL: wsUrl,
        reconnectDelay: 3000
      });

      let unsubscribe: (() => void) | null = null;

      client.onConnect = () => {
        const subscription = client.subscribe(`/topic/projects/${projectId}`, (message) => {
          observer.next(JSON.parse(message.body) as WsEvent);
        });
        unsubscribe = () => subscription.unsubscribe();
      };

      client.onStompError = (frame) => {
        observer.error(new Error(frame.body || 'Realtime connection failed'));
      };

      client.activate();

      return () => {
        if (unsubscribe) {
          unsubscribe();
        }
        client.deactivate();
      };
    });
  }
}
