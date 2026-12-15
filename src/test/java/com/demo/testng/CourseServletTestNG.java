package com.demo.testng;

import com.demo.model.Course;
import com.demo.model.User;
import com.demo.service.CourseService;
import com.demo.servlet.CourseServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * TestNG + Mockito cho CourseServlet (TC_NG_08 -> TC_NG_10) theo BR-COURSE-01, BR-COURSE-07.
 */
@Listeners(ExtentTestNGListener.class)
public class CourseServletTestNG {

    private CourseService courseService;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private CourseServlet courseServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        courseService = mock(CourseService.class);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);

        courseServlet = new CourseServlet(courseService);
    }

    @Test(groups = {"smoke"}, description = "TC_NG_08: CourseServlet.doGet khi chưa đăng nhập redirect /login và không gọi CourseService")
    public void testCourseDoGetUnauthenticatedRedirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        courseServlet.doGet(request, response);

        verify(response).sendRedirect("/login");
        verifyNoInteractions(courseService);
    }

    @Test(groups = {"regression"}, description = "TC_NG_09: CourseServlet.doGet tìm kiếm & CourseServlet.doPost thêm khóa học khi đã đăng nhập")
    public void testCourseDoGetSearchAndDoPostCreateAuthenticated() throws Exception {
        User admin = new User(1, "admin", "admin@coursehub.local", "Admin123", "ADMIN", true);
        List<Course> found = List.of(new Course(2, "CS-002", "Kiểm thử Tự động với Selenium", 1800000, 25, "Beginner"));

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);
        when(request.getParameter("keyword")).thenReturn("Selenium");
        when(courseService.search("Selenium")).thenReturn(found);

        courseServlet.doGet(request, response);

        verify(courseService).search("Selenium");
        verify(request).setAttribute("courses", found);
        verify(request).setAttribute("keyword", "Selenium");

        // Tiếp tục kiểm tra doPost tạo mới khóa học hợp lệ
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("CS-099");
        when(request.getParameter("name")).thenReturn("Docker for QA");
        when(request.getParameter("tuition")).thenReturn("2100000");
        when(request.getParameter("slots")).thenReturn("20");
        when(request.getParameter("level")).thenReturn("Intermediate");
        when(courseService.findAll()).thenReturn(found);

        courseServlet.doPost(request, response);

        verify(courseService).create("CS-099", "Docker for QA", 2100000.0, 20, "Intermediate");
        verify(request).setAttribute(eq("success"), eq("Thêm khóa học mới thành công"));
        verify(dispatcher, times(2)).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_NG_10: [BR-COURSE-01] CourseServlet.doPost khi chưa đăng nhập phải redirect /login và không được xóa/thêm dữ liệu")
    public void testCourseDoPostUnauthenticatedMustRedirectAndNotModifyData() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("1");

        courseServlet.doPost(request, response);

        // Theo BR-COURSE-01: POST /courses chưa đăng nhập phải redirect /login và tuyệt đối không gọi CourseService
        verify(response).sendRedirect("/login");
        verifyNoInteractions(courseService);
    }
}
