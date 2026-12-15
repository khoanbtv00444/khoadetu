package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import com.demo.servlet.LogoutServlet;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * TestNG + Mockito cho LoginServlet, RegisterServlet, LogoutServlet (TC_NG_01 -> TC_NG_07).
 */
@Listeners(ExtentTestNGListener.class)
public class AuthServletTestNG {

    private AuthService authService;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    private LoginServlet loginServlet;
    private RegisterServlet registerServlet;
    private LogoutServlet logoutServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);

        loginServlet = new LoginServlet(authService);
        registerServlet = new RegisterServlet(authService);
        logoutServlet = new LogoutServlet(authService);
    }

    @Test(groups = {"smoke"}, description = "TC_NG_01: LoginServlet.doGet khi chưa đăng nhập forward về login.jsp")
    public void testLoginDoGetWithoutSessionForwardsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        loginServlet.doGet(request, response);

        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"}, description = "TC_NG_02: LoginServlet.doGet khi đã đăng nhập redirect sang /courses")
    public void testLoginDoGetWithActiveSessionRedirectsToCourses() throws Exception {
        User admin = new User(1, "admin", "admin@coursehub.local", "Admin123", "ADMIN", true);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);

        loginServlet.doGet(request, response);

        verify(response).sendRedirect("/courses");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"smoke"}, description = "TC_NG_03: LoginServlet.doPost đăng nhập thành công lưu currentUser và redirect /courses")
    public void testLoginDoPostSuccessSetsSessionAndRedirects() throws Exception {
        User admin = new User(1, "admin", "admin@coursehub.local", "Admin123", "ADMIN", true);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(request.getSession(true)).thenReturn(session);

        loginServlet.doPost(request, response);

        verify(session).setAttribute("currentUser", admin);
        verify(response).sendRedirect("/courses");
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: LoginServlet.doPost sai thông tin hoặc tài khoản bị khóa forward login.jsp kèm error")
    public void testLoginDoPostInvalidAndLockedAccount() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("WrongPass");
        when(authService.login("admin", "WrongPass")).thenReturn(null);

        loginServlet.doPost(request, response);
        verify(request).setAttribute(eq("error"), contains("không đúng"));

        when(request.getParameter("username")).thenReturn("locked");
        when(request.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        loginServlet.doPost(request, response);
        verify(request).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher, times(2)).forward(request, response);
    }

    @Test(groups = {"smoke"}, description = "TC_NG_05: RegisterServlet.doPost hợp lệ gán success và forward login.jsp")
    public void testRegisterDoPostSuccessForwardsToLogin() throws Exception {
        when(request.getParameter("username")).thenReturn("newuser");
        when(request.getParameter("email")).thenReturn("newuser@coursehub.local");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");

        registerServlet.doPost(request, response);

        verify(authService).register("newuser", "newuser@coursehub.local", "Pass123", "Pass123");
        verify(request).setAttribute(eq("success"), contains("Đăng ký thành công"));
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_NG_06: RegisterServlet.doPost lỗi nghiệp vụ gán error, giữ username/email và forward register.jsp")
    public void testRegisterDoPostValidationErrorForwardsToRegister() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("email")).thenReturn("dup@coursehub.local");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("admin", "dup@coursehub.local", "Pass123", "Pass123"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập đã tồn tại"));

        registerServlet.doPost(request, response);

        verify(request).setAttribute("error", "Tên đăng nhập đã tồn tại");
        verify(request).setAttribute("username", "admin");
        verify(request).setAttribute("email", "dup@coursehub.local");
        verify(request).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"smoke"}, description = "TC_NG_07: LogoutServlet.doGet hủy session hiện tại và redirect /login")
    public void testLogoutDoGetInvalidatesSessionAndRedirects() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        logoutServlet.doGet(request, response);

        verify(session).invalidate();
        verify(response).sendRedirect("/login");
    }
}
