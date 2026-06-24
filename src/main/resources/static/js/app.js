document.addEventListener("DOMContentLoaded", () => {
    let mediaRecorder;
    let recordedChunks = [];
    let currentOrderId = "";
    let isCancelled = false;
    let timerInterval;
    let seconds = 0;
    let currentFacingMode = "environment";
    let currentStream = null;
    let alreadyDetected = false;
    let scanTimeout;
    let isScannerRunning = false;
    let lastInputTime = Date.now();

    const input = document.getElementById("scannerInput");
    const startBtn = document.getElementById("startBtn");
    const statusDiv = document.getElementById("status");
    const video = document.getElementById("preview");

    input.focus();

    input.addEventListener("input", () => {
    lastInputTime = Date.now();

    clearTimeout(scanTimeout);

    scanTimeout = setTimeout(() => {
        const value = input.value.trim();

        if (Date.now() - lastInputTime > 100) {
            if (value.length >= 8) {
                currentOrderId = value;
                input.value = "";

                statusDiv.textContent = "Gravando...";
                startRecording();
            }
            }
        }, 300);
    });

    input.addEventListener("keydown", (e) => {
    if (e.key === "Enter") {
        const value = input.value.trim();

        if (value.length >= 8) {
            currentOrderId = value;
            input.value = "";

            statusDiv.textContent = "Gravando...";
            startRecording();
            }
        }
    });

    startBtn.addEventListener("click", async () => {
        currentOrderId = input.value.trim();
        if (!currentOrderId) return;
        input.value = "";
        statusDiv.textContent = "Gravando...";
        startRecording();
    });

    async function startRecording() {
        try {
            if (isScannerRunning) {
                Quagga.stop();
                isScannerRunning = false;
            }
            const stream = await initCamera();

            if (mediaRecorder && mediaRecorder.state === "recording") {
                console.log("Já está gravando");
            return;
            }
            video.srcObject = stream;

            mediaRecorder = new MediaRecorder(stream, { mimeType: "video/webm; codecs=vp8", videoBitsPerSecond: 400000 });
            recordedChunks = [];

            mediaRecorder.ondataavailable = e => { if (e.data.size > 0) recordedChunks.push(e.data); };
            mediaRecorder.start();
            startTimer();
            console.log("Gravação iniciada");
            startAutoStop();
        } catch (err) {
            console.error("Erro ao acessar a câmera:", err);
            statusDiv.textContent = "Erro ao acessar a câmera!";
        }
    }

    function startAutoStop() {
        setTimeout(() => {
            if (mediaRecorder && mediaRecorder.state === "recording") stopRecording();
        }, 30000);
    }

    function cancelRecording() {
        if (!mediaRecorder || mediaRecorder.state !== "recording") return;
        isCancelled = true;
        resetTimer();
        mediaRecorder.stop();
        video.srcObject.getTracks().forEach(track => track.stop());
        recordedChunks = [];
        statusDiv.textContent = "Gravação cancelada";
        currentOrderId = "";
    }

    function startTimer() {
    clearInterval(timerInterval);
    seconds = 0;
    const timerEl = document.getElementById("timer");

        timerInterval = setInterval(() => {
            seconds++;

            let min = String(Math.floor(seconds / 60)).padStart(2, '0');
            let sec = String(seconds % 60).padStart(2, '0');

            timerEl.textContent = `⏱ ${min}:${sec}`;
        }, 1000);
    }

    function stopTimer() {
        clearInterval(timerInterval);
    }

    function resetTimer() {
        clearInterval(timerInterval);
        seconds = 0;
        document.getElementById("timer").textContent = "⏱ 00:00";
    }

    async function stopRecording() {
        if (!mediaRecorder || mediaRecorder.state !== "recording") return;
        isCancelled = false;
        stopTimer();
        mediaRecorder.stop();
        const tracks = video.srcObject.getTracks();
        tracks.forEach(track => track.stop());

        mediaRecorder.onstop = async () => {
            const blob = new Blob(recordedChunks, { type: "video/webm" });
            const formData = new FormData();
            formData.append("file", blob);
            formData.append("orderId", currentOrderId);

            try {
                await fetch("/api/upload", {
                    method: "POST",
                    body: formData
                });

                alert("Vídeo enviado!");
            } catch (err) {
                console.error(err);
                alert("Erro ao enviar vídeo");
            }

            setTimeout(() => location.reload(), 1000);
        };
    }

    window.switchCamera = function () {
    currentFacingMode = currentFacingMode === "environment" ? "user" : "environment";

    Quagga.stop();

    setTimeout(() => {
        startScanner();
    }, 300);
    };

    async function initCamera() {
    if (currentStream) {
        currentStream.getTracks().forEach(track => track.stop());
    }

    try {
        currentStream = await navigator.mediaDevices.getUserMedia({
            video: {
            facingMode: currentFacingMode,
            width: { ideal: 1280 },
            height: { ideal: 720 }
        }
        });
    } catch (err) {
        console.warn("Câmera específica não encontrada, usando padrão");

        currentStream = await navigator.mediaDevices.getUserMedia({
            video: true
        });
    }

    video.srcObject = currentStream;
    return currentStream;
    }

    window.stopRecording = stopRecording;
    window.cancelRecording = cancelRecording;

    window.startScanner = function () {
    alreadyDetected = false;
    statusDiv.textContent = "Aponte o código dentro do quadrado";

    Quagga.init({
    inputStream: {
        type: "LiveStream",
        target: document.getElementById('scanner'),
        constraints: {
            facingMode: currentFacingMode,
            width: { ideal: 1280 },
            height: { ideal: 720 }
        },
        area: {
            top: "25%",
            right: "5%",
            left: "5%",
            bottom: "25%"
        }
    },
    locator: {
        patchSize: "large",
        halfSample: true
    },
    frequency: 10,
    decoder: {
        readers: [
            "ean_reader",
            "code_128_reader"
        ]
    },
    locate: true
    }, function (err) {
        if (err) {
            console.error(err);
            statusDiv.textContent = "Erro ao abrir câmera";
            return;
        }
        Quagga.start();
        isScannerRunning = true;
    });

    Quagga.onDetected(function handler(data) {
        if (alreadyDetected) return;
        alreadyDetected = true;

        if (alreadyDetected) return;
        alreadyDetected = true;

        const code = data.codeResult.code;

        if (!/^\d{8,}$/.test(code)) {
            console.log("Leitura inválida:", code);
            alreadyDetected = false;
            return;
        }

        input.value = code;
        currentOrderId = code;

        statusDiv.textContent = "Código lido: " + code;

        Quagga.offDetected(handler);
        Quagga.stop();

        startRecording();
        });
    };
});