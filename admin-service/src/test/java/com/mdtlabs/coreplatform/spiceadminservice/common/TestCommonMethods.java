package com.mdtlabs.coreplatform.spiceadminservice.common;

import static org.mockito.Mockito.mockStatic;

import org.mockito.MockedStatic;

import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.util.CommonUtil;

/**
 * <p>
 *   This class has the common mock methods for static class.
 * </p>
 *
 * @author Divya S
 */
public class TestCommonMethods {

    private static MockedStatic<CommonUtil> commonUtil;
    private static MockedStatic<UserSelectedTenantContextHolder> userSelectedTenantContextHolder;

    public static void init() {
        commonUtil = mockStatic(CommonUtil.class);
        userSelectedTenantContextHolder = mockStatic(UserSelectedTenantContextHolder.class);
    }

    public static void getStaticMock() {
        commonUtil.when(CommonUtil::getAuthToken).thenReturn("BearerTest");
        userSelectedTenantContextHolder.when(UserSelectedTenantContextHolder::get).thenReturn(1L);
    }

    public static void cleanUp() {
        commonUtil.close();
        userSelectedTenantContextHolder.close();
    }
}
