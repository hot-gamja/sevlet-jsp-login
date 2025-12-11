<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>바둑(오목) 게임 - 오목 게임</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <header>
            <h1><a href="${pageContext.request.contextPath}/">오목 게임</a></h1>
            <div class="user-info">
                <span>환영합니다, <strong>${sessionScope.loginMember.name}</strong>님!</span>
                <a href="${pageContext.request.contextPath}/member/logout" class="btn btn-secondary">로그아웃</a>
            </div>
        </header>

        <main>
            <div class="board-container">
                <h2>바둑(오목) 페이지</h2>

                <div class="info-box">
                    <p>바둑(오목) 페이지입니다.</p>
                    <p><strong>TODO:</strong> 실제 게임 구현 예정</p>
                </div>

                <div class="placeholder-board">
                    <p>게임 보드가 여기에 표시됩니다.</p>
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

    <style>
        .user-info {
            display: flex;
            align-items: center;
            gap: 1rem;
        }

        header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 1rem 2rem;
            background-color: #f8f9fa;
            border-bottom: 2px solid #dee2e6;
        }

        .board-container {
            max-width: 800px;
            margin: 2rem auto;
            padding: 2rem;
        }

        .info-box {
            background-color: #e7f3ff;
            border: 1px solid #b3d9ff;
            border-radius: 4px;
            padding: 1.5rem;
            margin: 1rem 0;
        }

        .info-box p {
            margin: 0.5rem 0;
            font-size: 1.1rem;
        }

        .placeholder-board {
            background-color: #f8f9fa;
            border: 2px dashed #dee2e6;
            border-radius: 8px;
            padding: 4rem;
            margin: 2rem 0;
            text-align: center;
            min-height: 300px;
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .placeholder-board p {
            color: #6c757d;
            font-size: 1.2rem;
        }
    </style>
</body>
</html>
