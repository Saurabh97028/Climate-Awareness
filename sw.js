// Climate Awareness Service Worker for Native Device Push / System Tray Notifications
self.addEventListener('install', (event) => {
    self.skipWaiting();
});

self.addEventListener('activate', (event) => {
    event.waitUntil(self.clients.claim());
});

// Handle incoming notification clicks (focus app or open specific tab)
self.addEventListener('notificationclick', (event) => {
    event.notification.close();
    
    const targetUrl = event.notification.data && event.notification.data.url ? event.notification.data.url : './';
    
    event.waitUntil(
        self.clients.matchAll({ type: 'window', includeUncontrolled: true }).then((clientList) => {
            for (const client of clientList) {
                if (client.url && 'focus' in client) {
                    if (event.notification.data && event.notification.data.tab) {
                        client.postMessage({ type: 'SWITCH_TAB', tab: event.notification.data.tab });
                    }
                    return client.focus();
                }
            }
            if (self.clients.openWindow) {
                return self.clients.openWindow(targetUrl);
            }
        })
    );
});

// Listen for messages from web app
self.addEventListener('message', (event) => {
    if (event.data && event.data.type === 'SHOW_NOTIFICATION') {
        const payload = event.data.payload || {};
        self.registration.showNotification(payload.title || 'Climate Alert', {
            body: payload.body || '',
            icon: payload.icon || './assets/climate_awareness_logo.svg',
            badge: payload.badge || './assets/climate_awareness_logo.svg',
            vibrate: payload.vibrate || [200, 100, 200, 100, 200],
            tag: payload.tag || 'climate-alert',
            renotify: true,
            requireInteraction: payload.requireInteraction || false,
            data: payload.data || { url: './', tab: 'home' }
        });
    }
});
