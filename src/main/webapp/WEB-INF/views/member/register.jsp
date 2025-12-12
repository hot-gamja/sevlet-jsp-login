<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>회원가입 - 오목 게임</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <header>
            <h1><a href="${pageContext.request.contextPath}/">오목 게임</a></h1>
        </header>

        <main>
            <div class="form-container">
                <h2>회원가입</h2>

                <div id="errorMessage" class="alert alert-error" style="display: none;"></div>

                <div class="form-group">
                    <label for="username">아이디 <span class="required">*</span></label>
                    <input type="text" id="username" name="username" required
                           placeholder="아이디를 입력하세요">
                </div>

                <div class="form-group">
                    <label for="password">비밀번호 <span class="required">*</span></label>
                    <input type="password" id="password" name="password" required
                           placeholder="비밀번호를 입력하세요">
                </div>

                <div class="form-group">
                    <label for="name">이름 <span class="required">*</span></label>
                    <input type="text" id="name" name="name" required
                           placeholder="이름을 입력하세요">
                </div>

                <div class="form-group">
                    <label for="email">이메일</label>
                    <input type="email" id="email" name="email"
                           placeholder="example@email.com (선택사항)">
                </div>

                <div class="form-actions">
                    <button type="button" id="saveBtn" class="btn btn-primary">저장</button>
                    <button type="button" id="cancelBtn" class="btn btn-secondary">취소</button>
                </div>

                <div class="form-footer">
                    <a href="${pageContext.request.contextPath}/">메인으로 돌아가기</a>
                </div>
            </div>
        </main>

        <footer>
            <p>&copy; 2024 Omok Game. All rights reserved.</p>
        </footer>
    </div>

    <script>
        const contextPath = '${pageContext.request.contextPath}';

        // 저장 버튼 클릭 이벤트
        document.getElementById('saveBtn').addEventListener('click', async function() {
            const username = document.getElementById('username').value.trim();
            const password = document.getElementById('password').value.trim();
            const name = document.getElementById('name').value.trim();
            const email = document.getElementById('email').value.trim();

            // 필수 입력 검증
            if (!username || !password || !name) {
                showError('아이디, 비밀번호, 이름은 필수 입력 항목입니다.');
                return;
            }

            try {
                const response = await fetch(contextPath + '/member/register', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        username: username,
                        password: password,
                        name: name,
                        email: email
                    })
                });

                const result = await response.json();

                if (result.success) {
                    // 성공 시 첫 페이지(로그인 페이지)로 이동
                    alert(result.message);
                    location.href = contextPath + '/';
                } else {
                    // 실패 시 에러 메시지 출력
                    showError(result.message);
                }
            } catch (error) {
                console.error('회원가입 오류:', error);
                showError('회원가입 처리 중 오류가 발생했습니다.');
            }
        });

        // 취소 버튼 클릭 이벤트
        document.getElementById('cancelBtn').addEventListener('click', function() {
            location.href = contextPath + '/';
        });

        // 에러 메시지 표시 함수
        function showError(message) {
            const errorDiv = document.getElementById('errorMessage');
            errorDiv.textContent = message;
            errorDiv.style.display = 'block';

            // 3초 후 자동으로 숨김
            setTimeout(() => {
                errorDiv.style.display = 'none';
            }, 3000);
        }

        // Enter 키 이벤트 처리
        document.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                document.getElementById('saveBtn').click();
            }
        });
    </script>
</body>
</html>
