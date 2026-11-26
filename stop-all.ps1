# Stops every process listening on the workshop ports.
# Usage (from the EURIEKA folder):  powershell -ExecutionPolicy Bypass -File .\stop-all.ps1

foreach ($port in 8761, 8081, 8091, 8082, 8083, 8093, 8084, 8094) {
    $conns = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    foreach ($c in $conns) {
        $p = Get-Process -Id $c.OwningProcess -ErrorAction SilentlyContinue
        if ($p) {
            Write-Host "Stopping $($p.ProcessName) (PID $($p.Id)) on port $port"
            Stop-Process -Id $p.Id -Force
        }
    }
}
Write-Host 'Done.'
