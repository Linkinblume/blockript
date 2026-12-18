package main

import (
	"crypto/rand"
	_ "embed"
	"encoding/hex"
	"fmt"
	"net"
	"net/http"
	"io"
	"os"
	"os/exec"
	"path/filepath"
	"strings"
	"sync/atomic"
	"time"
)

//go:embed index.html
var indexHTML string

func main() {
	tokenBytes := make([]byte, 16)
	if _, err := rand.Read(tokenBytes); err != nil {
		return
	}
	token := hex.EncodeToString(tokenBytes)

	ln, err := net.Listen("tcp", "127.0.0.1:0")
	if err != nil {
		return
	}
	port := ln.Addr().(*net.TCPAddr).Port
	url := fmt.Sprintf("http://127.0.0.1:%d/%s/", port, token)

	var lastBeat atomic.Int64
	lastBeat.Store(time.Now().Unix())

	mux := http.NewServeMux()
	mux.HandleFunc("/", func(w http.ResponseWriter, r *http.Request) {
		if !strings.HasPrefix(r.URL.Path, "/"+token+"/") {
			http.NotFound(w, r)
			return
		}
		w.Header().Set("Cache-Control", "no-store")
		w.Header().Set("X-Content-Type-Options", "nosniff")
		w.Header().Set("Referrer-Policy", "no-referrer")
		if strings.HasSuffix(r.URL.Path, "/vault") {
			dir, _ := os.UserConfigDir()
			vaultDir := filepath.Join(dir, "Blockript")
			vaultPath := filepath.Join(vaultDir, "cofre.txt")
			if r.Method == http.MethodPost {
				body, err := io.ReadAll(io.LimitReader(r.Body, 6*1024*1024))
				if err == nil {
					os.MkdirAll(vaultDir, 0700)
					os.WriteFile(vaultPath, body, 0600)
				}
				w.WriteHeader(http.StatusNoContent)
				return
			}
			data, err := os.ReadFile(vaultPath)
			if err != nil {
				w.WriteHeader(http.StatusNoContent)
				return
			}
			w.Header().Set("Content-Type", "text/plain; charset=utf-8")
			w.Write(data)
			return
		}
		if strings.HasSuffix(r.URL.Path, "/beat") {
			lastBeat.Store(time.Now().Unix())
			w.WriteHeader(http.StatusNoContent)
			return
		}
		w.Header().Set("Content-Type", "text/html; charset=utf-8")
		beat := `<script>setInterval(()=>fetch("beat",{method:"POST"}).catch(()=>{}),5000);</script>`
		fmt.Fprint(w, strings.Replace(indexHTML, "</body>", beat+"</body>", 1))
	})

	server := &http.Server{Handler: mux, ReadHeaderTimeout: 5 * time.Second}
	go server.Serve(ln)

	// Abre no navegador padrao do Windows.
	exec.Command("rundll32", "url.dll,FileProtocolHandler", url).Start()

	// Encerra sozinho quando a aba e fechada (sem heartbeat por 20s).
	for {
		time.Sleep(5 * time.Second)
		if time.Now().Unix()-lastBeat.Load() > 20 {
			return
		}
	}
}
