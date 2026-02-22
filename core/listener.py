import threading
import pyaudio
import numpy as np
import openwakeword
from openwakeword.model import Model

class Ear:
    def __init__(self, on_wake=None):
        self.chunk_size = 1280
        self.format = pyaudio.paInt16
        self.channels = 1
        self.rate = 16000
        self.on_wake = on_wake
        self.is_running = False
        
        # Load Wake Word Model
        # This will auto-download 'hey_jarvis' if not present
        print("Loading Wake Word Model...")
        try:
            openwakeword.utils.download_models(["hey_jarvis_v0.1"])
            self.owwModel = Model(wakeword_models=["hey_jarvis_v0.1"])
        except Exception as e:
            print(f"Error loading model: {e}")
            self.owwModel = None

        self.p = pyaudio.PyAudio()

    def listen(self):
        """Starts the listening loop in a daemon thread."""
        self.is_running = True
        self.thread = threading.Thread(target=self._listen_loop)
        self.thread.daemon = True
        self.thread.start()

    def _listen_loop(self):
        stream = self.p.open(
            format=self.format,
            channels=self.channels,
            rate=self.rate,
            input=True,
            frames_per_buffer=self.chunk_size
        )
        
        print("Ear is listening for 'Hey Jarvis'...")
        
        while self.is_running:
            data = np.frombuffer(stream.read(self.chunk_size), dtype=np.int16)
            
            # Feed to openWakeWord
            if self.owwModel:
                prediction = self.owwModel.predict(data)
                
                # Check for activation
                # prediction is a dict: {'hey_jarvis_v0.1': 0.002, ...}
                for mdl in self.owwModel.prediction_buffer.keys():
                    scores = list(self.owwModel.prediction_buffer[mdl])
                    if scores[-1] > 0.5: # Threshold
                        print(f"Wake Word Detected! ({mdl})")
                        if self.on_wake:
                            self.on_wake()
                        # Reset buffer to avoid multiple triggers
                        self.owwModel.reset()
                        
    def stop(self):
        self.is_running = False

if __name__ == "__main__":
    def wake_callback():
        print("I am awake!")
        
    ear = Ear(on_wake=wake_callback)
    ear.listen()
    
    import time
    try:
        while True:
            time.sleep(1)
    except KeyboardInterrupt:
        ear.stop()
