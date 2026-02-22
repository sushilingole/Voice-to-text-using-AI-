from core.listener import Ear
from core.speaker import Mouth
import time
import sys
from PyQt6.QtWidgets import QApplication, QSystemTrayIcon, QMenu
from PyQt6.QtGui import QIcon

class JarvisBrain:
    def __init__(self):
        self.mouth = Mouth()
        self.ear = Ear(on_wake=self.wake_detected)
        
    def start(self):
        self.ear.listen()
        self.mouth.speak("System Online. I am listening.")
        
    def wake_detected(self):
        print("Brain: Wake Detected")
        self.mouth.speak("Yes sir?")
        # TODO: Trigger Listening for Command

def main():
    print("Initializing JARVIS-PC...")
    
    # Initialize Core Logic
    brain = JarvisBrain()
    brain.start()
    
    # Initialize UI
    app = QApplication(sys.argv)
    app.setQuitOnLastWindowClosed(False)
    
    tray_icon = QSystemTrayIcon(app)
    tray_icon.setIcon(app.style().standardIcon(app.style().StandardPixmap.SP_ComputerIcon))
    
    menu = QMenu()
    quit_action = menu.addAction("Exit JARVIS")
    quit_action.triggered.connect(app.quit)
    tray_icon.setContextMenu(menu)
    
    tray_icon.show()
    
    print("JARVIS-PC is running in the background. Say 'Hey Jarvis' to test.")
    
    sys.exit(app.exec())

if __name__ == "__main__":
    main()
