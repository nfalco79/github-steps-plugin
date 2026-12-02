/*
 * Copyright 2026 Nikolas Falco
 *
 * Licensed under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package io.github.nfalco79.jenkins.plugins.github.steps.internal.whitelist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Set;

import org.jenkinsci.plugins.scriptsecurity.sandbox.whitelists.Whitelisted;
import org.junit.jupiter.api.Test;

import io.github.nfalco79.jenkins.plugins.github.steps.dto.GHCommitDetail;
import io.github.nfalco79.jenkins.plugins.github.steps.dto.GHPullRequestDetail;

class GHBeansWhitelistTest {
    private static final Set<Method> PIPELINE_ACCESSORS;

    static {
        try {
            PIPELINE_ACCESSORS = Set.of(
                    GHCommitDetail.class.getMethod("getParents"),
                    GHCommitDetail.class.getMethod("getCommit"),
                    GHCommitDetail.class.getMethod("getSha"),
                    GHCommitDetail.Commit.class.getMethod("getAuthor"),
                    GHCommitDetail.Commit.class.getMethod("getMessage"),
                    GHCommitDetail.User.class.getMethod("getEmail"),
                    GHCommitDetail.User.class.getMethod("getName"),
                    GHPullRequestDetail.class.getMethod("getRequestedReviewers"));
        } catch (NoSuchMethodException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @Test
    void permitsOnlyAccessorsUsedByPipelines() throws Exception {
        GHBeansWhitelist whitelist = new GHBeansWhitelist();
        assertAccessorPermissions(whitelist, GHCommitDetail.class);
        assertAccessorPermissions(whitelist, GHPullRequestDetail.class);
    }

    private void assertAccessorPermissions(GHBeansWhitelist whitelist, Class<?> type) {
        for (Method method : type.getDeclaredMethods()) {
            if (Modifier.isPublic(method.getModifiers()) && !method.isSynthetic()) {
                assertEquals(PIPELINE_ACCESSORS.contains(method),
                        whitelist.permitsMethod(method, null, new Object[0]), method.toString());
                assertFalse(method.isAnnotationPresent(Whitelisted.class), method.toString());
            }
        }
        for (Class<?> nested : type.getDeclaredClasses()) {
            assertAccessorPermissions(whitelist, nested);
        }
    }
}
