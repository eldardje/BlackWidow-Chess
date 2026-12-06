@echo off
rem Graph-based castling tests (Prime Path Coverage) for WhitePlayer and BlackPlayer.calculateKingCastles.
rem Needs JDK 21+ and Python 3 with python-chess 1.11.2 (pip install chess==1.11.2). Run from the BlackWidow-Chess folder.
rem The instrumented copies in tools\graphtests\instrumented differ from src only by GraphTrace calls; src is not changed.
rem Output: out\graphtests\graph_results.csv (same format as test\data\graphtests\graph_results.csv).
setlocal
set "OUT=out\graphtests"
if exist %OUT% rmdir /s /q %OUT%
mkdir %OUT%\classes
javac -nowarn -d %OUT%\classes -sourcepath src ^
  tools\graphtests\instrumented\com\chess\engine\player\WhitePlayer.java ^
  tools\graphtests\instrumented\com\chess\engine\player\BlackPlayer.java ^
  tools\graphtests\instrumented\com\chess\engine\player\GraphTrace.java ^
  tools\graphtests\CastleGraphRunner.java src\com\chess\pgn\FenUtilities.java
if errorlevel 1 exit /b 1
pushd %OUT%
python ..\..\tools\graphtests\gen_cases.py || (popd & exit /b 1)
java -cp classes CastleGraphRunner cases.tsv > results.tsv || (popd & exit /b 1)
python ..\..\tools\graphtests\compare.py
set "RC=%errorlevel%"
popd
exit /b %RC%
