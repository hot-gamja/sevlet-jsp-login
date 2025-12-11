<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>오목 게임 - 메인</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <header>
            <h1>오목 게임</h1>
            <nav>
                <c:choose>
                    <c:when test="${not empty sessionScope.loginMember}">
                        <span>환영합니다, <strong>${sessionScope.nickname}</strong>님!</span>
                        <a href="${pageContext.request.contextPath}/member/logout">로그아웃</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/member/login">로그인</a>
                        <a href="${pageContext.request.contextPath}/member/register">회원가입</a>
                    </c:otherwise>
                </c:choose>
            </nav>
        </header>

        <main>
            <section class="main-content">
                <h2>오목 게임에 오신 것을 환영합니다!</h2>

                <c:choose>
                    <c:when test="${not empty sessionScope.loginMember}">
                        <div class="game-menu">
                            <h3>게임 메뉴</h3>
                            <ul>
                                <li><a href="${pageContext.request.contextPath}/game/create">새 게임 만들기</a></li>
                                <li><a href="${pageContext.request.contextPath}/game/list">게임 목록</a></li>
                                <li><a href="${pageContext.request.contextPath}/game/ranking">랭킹</a></li>
                            </ul>
                        </div>

                        <div class="user-stats">
                            <h3>내 전적</h3>
                            <p>승: ${sessionScope.loginMember.winCount}승</p>
                            <p>패: ${sessionScope.loginMember.loseCount}패</p>
                            <p>무: ${sessionScope.loginMember.drawCount}무</p>
                            <p>승률: ${String.format("%.2f", sessionScope.loginMember.winRate)}%</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="welcome-message">
                            <p>오목 게임을 즐기시려면 로그인이 필요합니다.</p>
                            <div class="action-buttons">
                                <a href="${pageContext.request.contextPath}/member/login" class="btn btn-primary">로그인</a>
                                <a href="${pageContext.request.contextPath}/member/register" class="btn btn-secondary">회원가입</a>
                            </div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>

            <section class="game-rules">
                <h3>게임 규칙</h3>
                <ul>
                    <li>오목은 바둑판에서 같은 색의 돌을 5개 연속으로 놓으면 이기는 게임입니다.</li>
                    <li>가로, 세로, 대각선 어느 방향이든 5개가 연속되면 승리합니다.</li>
                    <li>6개 이상 연속으로 놓는 것은 승리로 인정되지 않을 수 있습니다 (룰에 따라 다름).</li>
                </ul>
            </section>
        </main>

        <footer>
            <p>&copy; 2024 Omok Game. All rights reserved.</p>
        </footer>
    </div>
</body>
</html>
