$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '..')
$out = Join-Path ([System.IO.Path]::GetTempPath()) ("MathQuiz-" + [Guid]::NewGuid())
try {
    New-Item -ItemType Directory -Path $out | Out-Null
    $core = "app/src/main/java/com/example/mathquizapplication"
    & javac -encoding UTF-8 --release 8 -d $out "$core/Difficulty.java" "$core/QuizSession.java" "$core/PasswordHasher.java" "tools/MathQuizCoreChecks.java"
    if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
    & java -cp $out com.example.mathquizapplication.MathQuizCoreChecks
    if ($LASTEXITCODE -ne 0) { throw 'Core tests failed.' }
} finally {
    Remove-Item $out -Recurse -Force -ErrorAction SilentlyContinue
    Pop-Location
}
