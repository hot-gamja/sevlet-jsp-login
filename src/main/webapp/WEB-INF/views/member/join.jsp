<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>회원가입 - 오목 게임</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            padding: 20px;
        }

        .join-container {
            background: white;
            padding: 40px;
            border-radius: 10px;
            box-shadow: 0 10px 25px rgba(0, 0, 0, 0.2);
            width: 100%;
            max-width: 450px;
        }

        .join-header {
            text-align: center;
            margin-bottom: 30px;
        }

        .join-header h1 {
            color: #333;
            font-size: 28px;
            margin-bottom: 10px;
        }

        .join-header p {
            color: #666;
            font-size: 14px;
        }

        .form-group {
            margin-bottom: 20px;
        }

        .form-group label {
            display: block;
            margin-bottom: 8px;
            color: #333;
            font-weight: 500;
            font-size: 14px;
        }

        .required {
            color: #dc3545;
        }

        .form-group input {
            width: 100%;
            padding: 12px 15px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
            transition: border-color 0.3s;
        }

        .form-group input:focus {
            outline: none;
            border-color: #667eea;
        }

        .error-message {
            color: #dc3545;
            font-size: 14px;
            margin-bottom: 20px;
            padding: 10px;
            background-color: #f8d7da;
            border: 1px solid #f5c6cb;
            border-radius: 5px;
            display: none;
        }

        .error-message.show {
            display: block;
        }

        .btn-group {
            display: flex;
            gap: 10px;
            margin-top: 30px;
        }

        .btn {
            flex: 1;
            padding: 12px;
            border: none;
            border-radius: 5px;
            font-size: 16px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s;
        }

        .btn-primary {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
        }

        .btn-primary:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
        }

        .btn-primary:active {
            transform: translateY(0);
        }

        .btn-primary:disabled {
            opacity: 0.6;
            cursor: not-allowed;
            transform: none;
        }

        .btn-secondary {
            background: white;
            color: #667eea;
            border: 2px solid #667eea;
        }

        .btn-secondary:hover {
            background: #f8f9fa;
        }
    </style>
</head>
<body>
    <div class="join-container">
        <div class="join-header">
            <h1>회원가입</h1>
            <p>오목 게임에 오신 것을 환영합니다</p>
        </div>

        <div id="errorMessage" class="error-message"></div>

        <div class="form-group">
            <label for="joinLoginId">아이디 <span class="required">*</span></label>
            <input type="text" id="joinLoginId" name="joinLoginId" required placeholder="아이디를 입력하세요">
        </div>

        <div class="form-group">
            <label for="joinPassword">비밀번호 <span class="required">*</span></label>
            <input type="password" id="joinPassword" name="joinPassword" required placeholder="비밀번호를 입력하세요">
        </div>

        <div class="form-group">
            <label for="joinName">이름 <span class="required">*</span></label>
            <input type="text" id="joinName" name="joinName" required placeholder="이름을 입력하세요">
        </div>

        <div class="form-group">
            <label for="joinEmail">이메일</label>
            <input type="email" id="joinEmail" name="joinEmail" placeholder="example@email.com (선택사항)">
        </div>

        <div class="btn-group">
            <button type="button" class="btn btn-primary" id="saveBtn">저장</button>
            <button type="button" class="btn btn-secondary" id="cancelBtn">취소</button>
        </div>
    </div>

    <script>
        const saveBtn = document.getElementById('saveBtn');
        const cancelBtn = document.getElementById('cancelBtn');
        const errorMessage = document.getElementById('errorMessage');

        // 저장 버튼 클릭 이벤트
        saveBtn.addEventListener('click', async () => {
            const joinLoginId = document.getElementById('joinLoginId').value.trim();
            const joinPassword = document.getElementById('joinPassword').value.trim();
            const joinName = document.getElementById('joinName').value.trim();
            const joinEmail = document.getElementById('joinEmail').value.trim();

            // 필수 입력 검증
            if (!joinLoginId || !joinPassword || !joinName) {
                showError('아이디, 비밀번호, 이름은 필수 입력 항목입니다.');
                return;
            }

            // 저장 버튼 비활성화
            saveBtn.disabled = true;
            saveBtn.textContent = '저장 중...';
            hideError();

            try {
                const response = await fetch('${pageContext.request.contextPath}/member/join', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        loginId: joinLoginId,
                        password: joinPassword,
                        name: joinName,
                        email: joinEmail
                    })
                });

                const result = await response.json();

                if (result.success) {
                    // 성공 시 첫 페이지로 이동
                    alert(result.message || '회원가입이 완료되었습니다.');
                    location.href = '${pageContext.request.contextPath}/';
                } else {
                    // 실패 시 에러 메시지 표시
                    showError(result.message || '회원가입에 실패했습니다.');
                }
            } catch (error) {
                console.error('회원가입 오류:', error);
                showError('회원가입 처리 중 오류가 발생했습니다.');
            } finally {
                // 저장 버튼 다시 활성화
                saveBtn.disabled = false;
                saveBtn.textContent = '저장';
            }
        });

        // 취소 버튼 클릭 이벤트
        cancelBtn.addEventListener('click', () => {
            location.href = '${pageContext.request.contextPath}/';
        });

        // 에러 메시지 표시 함수
        function showError(message) {
            errorMessage.textContent = message;
            errorMessage.classList.add('show');
        }

        // 에러 메시지 숨기기 함수
        function hideError() {
            errorMessage.classList.remove('show');
        }

        // Enter 키 이벤트 처리
        document.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                saveBtn.click();
            }
        });
    </script>
</body>
</html>
