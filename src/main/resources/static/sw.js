self.addEventListener('push', function(event) {

    const data = event.data.json();

    const options = {
        body: data.body,
        icon: '/images/texasfarm.png',
        badge: '/images/texasfarm.png'
    };

    event.waitUntil(
        self.registration.showNotification(data.title, options)
    );

});