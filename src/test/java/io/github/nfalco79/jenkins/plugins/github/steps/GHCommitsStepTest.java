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
package io.github.nfalco79.jenkins.plugins.github.steps;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition;
import org.jenkinsci.plugins.workflow.job.WorkflowJob;
import org.jenkinsci.plugins.workflow.job.WorkflowRun;
import org.jenkinsci.plugins.workflow.steps.Step;
import org.jenkinsci.plugins.workflow.steps.StepContext;
import org.jenkinsci.plugins.workflow.steps.StepDescriptor;
import org.jenkinsci.plugins.workflow.steps.StepExecution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.jvnet.hudson.test.TestExtension;
import org.jvnet.hudson.test.junit.jupiter.JenkinsSessionExtension;
import org.kohsuke.stapler.DataBoundConstructor;

import com.cloudbees.plugins.credentials.CredentialsScope;
import com.cloudbees.plugins.credentials.SystemCredentialsProvider;
import com.cloudbees.plugins.credentials.impl.UsernamePasswordCredentialsImpl;
import com.sun.net.httpserver.HttpServer;

import edu.umd.cs.findbugs.annotations.NonNull;

class GHCommitsStepTest {
    @RegisterExtension
    private final JenkinsSessionExtension sessions = new JenkinsSessionExtension();

    @Test
    void commitsSurviveRestartInSandbox() throws Throwable {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            String body;
            if (path.equals("/repos/acme/project")) {
                body = "{\"name\":\"project\",\"full_name\":\"acme/project\",\"owner\":{\"login\":\"acme\"}}";
            } else if (path.equals("/repos/acme/project/pulls/1")) {
                body = """
                        {"id":42,"number":1,"title":"Fix a bug","body":"Details","state":"open",
                         "url":"http://127.0.0.1:%d/repos/acme/project/pulls/1",
                         "html_url":"https://example.test/acme/project/pull/1",
                         "created_at":"2026-01-02T03:04:05Z","updated_at":"2026-01-03T03:04:05Z",
                         "draft":true,"merged":false,"mergeable":true,"mergeable_state":"clean",
                         "commits":2,"additions":4,"deletions":1,"changed_files":2,
                         "user":{"id":1,"login":"alice"},
                         "assignees":[{"id":2,"login":"bob"}],
                         "requested_reviewers":[{"id":3,"login":"reviewer"}],
                         "labels":[{"id":4,"name":"bug","color":"ff0000"}],
                         "base":{"ref":"main","sha":"base-sha","label":"acme:main",
                                 "repo":{"name":"project","full_name":"acme/project","default_branch":"main"}},
                         "head":{"ref":"fix","sha":"head-sha","label":"fork:fix",
                                 "user":{"login":"alice"},"repo":null}}
                        """.formatted(server.getAddress().getPort());
            } else if (path.equals("/repos/acme/project/pulls/1/commits")) {
                body = """
                        [{"sha":"abc","url":"https://api.example.test/commit/abc",
                          "html_url":"https://example.test/commit/abc",
                          "comments_url":"https://api.example.test/comments",
                          "parents":[{"sha":"parent","url":"https://api.example.test/commit/parent",
                                      "html_url":"https://example.test/commit/parent"}],
                          "commit":{"message":"hello","comment_count":2,
                                    "author":{"name":"Alice","email":"alice@example.test","date":"2026-01-02T03:04:05Z"},
                                    "committer":{"name":"Bob","email":"bob@example.test","date":"2026-01-03T03:04:05Z"},
                                    "tree":{"sha":"tree","url":"https://api.example.test/tree/tree"},
                                    "url":"https://api.example.test/git/commits/abc"}},
                         {"sha":"def","parents":[],"commit":{"message":"second"}}]
                        """;
            } else {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (var out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
        try {
            sessions.then(j -> {
                SystemCredentialsProvider.getInstance().getCredentials().add(new UsernamePasswordCredentialsImpl(
                        CredentialsScope.GLOBAL, "github", null, "user", "token"));
                WorkflowJob job = j.createProject(WorkflowJob.class, "commits");
                job.setDefinition(new CpsFlowDefinition("""
                        def commits
                        def pr
                        node {
                        commits = ghCommits(owner: 'acme', repository: 'project', prId: 1,
                            credentialsId: 'github', serverURL: '%s')
                        pr = ghPullRequest(owner: 'acme', repository: 'project', prId: 1,
                            credentialsId: 'github', serverUrl: '%s')
                        }
                        holdForRestart()
                        assert commits.size() == 2
                        assert commits[0].sha == 'abc'
                        assert commits[0].getSha() == 'abc'
                        assert commits[0].commit.message == 'hello'
                        assert commits[0].commit.author.name == 'Alice'
                        assert commits[0].commit.author.email == 'alice@example.test'
                        assert commits[0].parents.size() == 1
                        assert commits[1].commit.author == null
                        assert commits[1].parents.length == 0
                        assert pr.requestedReviewers.size() == 1
                        def denied = false
                        try {
                            pr.title
                        } catch (org.jenkinsci.plugins.scriptsecurity.sandbox.RejectedAccessException ignored) {
                            denied = true
                        }
                        assert denied
                        denied = false
                        try {
                            commits[0].url
                        } catch (org.jenkinsci.plugins.scriptsecurity.sandbox.RejectedAccessException ignored) {
                            denied = true
                        }
                        assert denied
                        denied = false
                        try {
                            commits[0].commit.author.username
                        } catch (org.jenkinsci.plugins.scriptsecurity.sandbox.RejectedAccessException ignored) {
                            denied = true
                        }
                        assert denied
                        """.formatted("http://127.0.0.1:" + server.getAddress().getPort(),
                                "http://127.0.0.1:" + server.getAddress().getPort()), true));
                WorkflowRun run = job.scheduleBuild2(0).waitForStart();
                j.waitForMessage("waiting for restart", run);
            });
            sessions.then(j -> {
                WorkflowRun run = j.jenkins.getItemByFullName("commits", WorkflowJob.class).getLastBuild();
                for (StepExecution execution : run.getExecution().getCurrentExecutions(true).get()) {
                    if (execution instanceof HoldExecution) {
                        execution.getContext().onSuccess(null);
                    }
                }
                j.assertBuildStatusSuccess(j.waitForCompletion(run));
            });
        } finally {
            server.stop(0);
        }
    }

    public static class HoldStep extends Step {
        @DataBoundConstructor
        public HoldStep() {
        }

        @Override
        public StepExecution start(StepContext context) {
            return new HoldExecution(context);
        }

        @TestExtension
        public static class DescriptorImpl extends StepDescriptor {
            @Override
            public String getFunctionName() {
                return "holdForRestart";
            }

            @NonNull
            @Override
            public String getDisplayName() {
                return "Hold for restart";
            }

            @Override
            public Set<? extends Class<?>> getRequiredContext() {
                return Set.of(hudson.model.TaskListener.class);
            }
        }
    }

    public static class HoldExecution extends StepExecution {
        private static final long serialVersionUID = 1L;

        HoldExecution(StepContext context) {
            super(context);
        }

        @Override
        public boolean start() throws Exception {
            getContext().get(hudson.model.TaskListener.class).getLogger().println("waiting for restart");
            return false;
        }
    }
}
