import pyttsx3
import threading

class Mouth:
    def __init__(self):
        self.engine = pyttsx3.init()
        self.lock = threading.Lock()
        
        # Configure voice (optional: select a specific voice)
        voices = self.engine.getProperty('voices')
        # Try to find a female voice or a specific ID if needed, defaults to system default
        for voice in voices:
            if "Zira" in voice.name: # Windows standard female voice
                self.engine.setProperty('voice', voice.id)
                break
                
        self.engine.setProperty('rate', 170) # Slightly faster conversation speed

    def speak(self, text):
        """Speaks the text in a non-blocking way using a thread."""
        if not text:
            return
            
        print(f"JARVIS: {text}")
        
        # Run in a separate thread so it doesn't block the UI/Brain
        t = threading.Thread(target=self._run_speech, args=(text,))
        t.start()
        
    def _run_speech(self, text):
        with self.lock:
            try:
                self.engine.say(text)
                self.engine.runAndWait()
            except RuntimeError:
                # Handle cases where runAndWait is called inside the loop
                pass

if __name__ == "__main__":
    mouth = Mouth()
    mouth.speak("Hello sir, I am ready.")
