package com.shafigag.mb.security;

import com.shafigag.mb.data.entities.Role;
import com.shafigag.mb.data.entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtTokenProviderTest {

    @InjectMocks
    private JwtTokenProvider jwtTokenProvider;

    private User user;
    private static final String SECRET = "mySecretKeyForJWTTokenGenerationThatIsAtLeast512BitsLongForHS512AlgorithmToWorkProperlyAndSecurelyInProduction1234567890";
    private static final Long EXPIRATION = 86400000L; // 24 hours

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtTokenProvider, "secret", SECRET);
        ReflectionTestUtils.setField(jwtTokenProvider, "expiration", EXPIRATION);

        user = new User();
        user.setId(1L);
        user.setUserName("testuser");
        user.setPassword("password");
        user.setRole(Role.USER);
    }

    @Test
    void testGenerateToken_Success() {
        String token = jwtTokenProvider.generateToken(user);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testExtractUsername_Success() {
        String token = jwtTokenProvider.generateToken(user);

        String username = jwtTokenProvider.extractUsername(token);

        assertEquals("testuser", username);
    }

    @Test
    void testExtractExpiration_Success() {
        String token = jwtTokenProvider.generateToken(user);

        Date expiration = jwtTokenProvider.extractExpiration(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void testValidateToken_ValidToken_Success() {
        String token = jwtTokenProvider.generateToken(user);

        Boolean isValid = jwtTokenProvider.validateToken(token, user);

        assertTrue(isValid);
    }

    @Test
    void testValidateToken_InvalidUsername_Failure() {
        String token = jwtTokenProvider.generateToken(user);
        User differentUser = new User();
        differentUser.setUserName("differentuser");
        differentUser.setRole(Role.USER);

        Boolean isValid = jwtTokenProvider.validateToken(token, differentUser);

        assertFalse(isValid);
    }

    @Test
    void testExtractClaim_Success() {
        String token = jwtTokenProvider.generateToken(user);

        String username = jwtTokenProvider.extractUsername(token);

        assertEquals("testuser", username);
    }

    @Test
    void testTokenContainsCorrectClaims() {
        String token = jwtTokenProvider.generateToken(user);

        String username = jwtTokenProvider.extractUsername(token);
        Date expiration = jwtTokenProvider.extractExpiration(token);

        assertEquals("testuser", username);
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }
}

