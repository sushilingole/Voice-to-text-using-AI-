@echo off
echo ==============================================
echo      JARVIS-PC SETUP & RUN
echo ==============================================

echo [1/3] Checking Python...
python --version
if %errorlevel% neq 0 (
    echo ERROR: Python is still not detected!
    echo Please make sure you installed Python and checked "Add to PATH".
    echo Then restart your computer.
    pause
    exit /b
)

echo [2/3] Creating Virtual Environment...
if not exist venv (
    python -m venv venv
)
call venv\Scripts\activate

echo [3/3] Installing Dependencies (This may take a while)...
pip install -r requirements.txt

echo ==============================================
echo      STARTING JARVIS...
echo ==============================================
python main.py
pause
