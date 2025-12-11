<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>로그인 - 오목 게임</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <header>
            <h1><a href="${pageContext.request.contextPath}/">오목 게임</a></h1>
        </header>

        <main>
            <div class="form-container">
                <h2>로그인</h2>

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-error">
                        ${errorMessage}
                    </div>
                </c:if>

                <c:if test="${not empty successMessage}">
                    <div class="alert alert-success">
                        ${successMessage}
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/member/login" method="post">
                    <div class="form-group">
                        <label for="loginId">아이디</label>
                        <input type="text" id="loginId" name="loginId" required
                               placeholder="아이디를 입력하세요" autofocus>
                    </div>

                    <div class="form-group">
                        <label for="password">비밀번호</label>
                        <input type="password" id="password" name="password" required
                               placeholder="비밀번호를 입력하세요">
                    </div>

                    <div class="form-actions">
                        <button type="submit" class="btn btn-primary">로그인</button>
                        <a href="${pageContext.request.contextPath}/member/register" class="btn btn-secondary">회원가입</a>
                    </div>
                </form>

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
        // 폼 검증
        document.querySelector('form').addEventListener('submit', function(e) {
            const loginId = document.getElementById('loginId').value.trim();
            const password = document.getElementById('password').value.trim();

            if (!loginId || !password) {
                e.preventDefault();
                alert('아이디와 비밀번호를 모두 입력해주세요.');
            }
        });
    </script>
</body>
</html>
