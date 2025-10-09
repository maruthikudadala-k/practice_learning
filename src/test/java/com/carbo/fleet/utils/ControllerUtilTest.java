
package com.carbo.fleet.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.provider.OAuth2Authentication;

import javax.servlet.http.HttpServletRequest;
import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class ControllerUtilTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private OAuth2Authentication oauth2Authentication;

    @Test
    public void shouldReturnOrganizationIdWhenValidRequest() {
        Map<String, Object> details = new HashMap<>();
        details.put("organizationId", "org123");
        Mockito.when(request.getUserPrincipal()).thenReturn(oauth2Authentication);
        Mockito.when(oauth2Authentication.getUserAuthentication()).thenReturn(Mockito.mock(Principal.class));
        Mockito.when(oauth2Authentication.getUserAuthentication().getDetails()).thenReturn(details);

        String result = ControllerUtil.getOrganizationId(request);
        assertEquals("org123", result);
    }

    @Test
    public void shouldReturnOrganizationTypeWhenValidRequest() {
        Map<String, Object> details = new HashMap<>();
        details.put("organizationType", "typeA");
        Mockito.when(request.getUserPrincipal()).thenReturn(oauth2Authentication);
        Mockito.when(oauth2Authentication.getUserAuthentication()).thenReturn(Mockito.mock(Principal.class));
        Mockito.when(oauth2Authentication.getUserAuthentication().getDetails()).thenReturn(details);

        String result = ControllerUtil.getOrganizationType(request);
        assertEquals("typeA", result);
    }

    @Test
    public void shouldReturnUserNameWhenValidRequest() {
        Map<String, Object> details = new HashMap<>();
        details.put("userName", "john.doe");
        Mockito.when(request.getUserPrincipal()).thenReturn(oauth2Authentication);
        Mockito.when(oauth2Authentication.getUserAuthentication()).thenReturn(Mockito.mock(Principal.class));
        Mockito.when(oauth2Authentication.getUserAuthentication().getDetails()).thenReturn(details);

        String result = ControllerUtil.getUserName(request);
        assertEquals("john.doe", result);
    }
}
