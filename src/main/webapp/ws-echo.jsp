<%@ page contentType="text/html; charset=UTF-8" %>
<!doctype html>
<html>
<head>
  <meta charset="UTF-8"/>
  <title>WebSocket Echo Test</title>
  <style>
    body { font-family: sans-serif; }
    #log { white-space: pre-wrap; border: 1px solid #ddd; padding: 12px; height: 240px; overflow: auto; }
  </style>
</head>
<body>
  <h2>WebSocket Echo</h2>

  <div>
    <input id="msg" placeholder="메시지 입력" />
    <button id="send">Send</button>
    <button id="close">Close</button>
  </div>

  <h3>Log</h3>
  <div id="log"></div>

  <script>
    const log = (s) =>{
        const el = document.getElementById("log");    
        el.innerText += s + "\n";//
        el.scrollTop = el.scrollHeight;//스크롤바 아래 고정
    };
    onst ctx = "<%= request.getContextPath() %>"; // 예: /omok-ws-echo
    const wsUrl = `ws://${location.host}${ctx}/ws/echo`; // https면 wss:// 써야 함
    log("Connecting to: " + wsUrl);

    const socket = new WebSocket(wsUrl);

    ws.onopen = () => {
        log("WebSocket 연결 성공");
    };
    ws.onmessage = (event) => {
        log("수신: " + event.data);
    };
    ws.onclose = () => {
        log("WebSocket 연결 종료");
    }; 
    ws.onerror = (error) => {
        log("WebSocket 오류: " + error);
    };
    document.getElementById("send").onclick = () => {
      const v = document.getElementById("msg").value;
      ws.send(v);
      log("[send] " + v);
    };

    document.getElementById("close").onclick = () => ws.close();
  </script>
</body>
</html>
