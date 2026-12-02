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
package io.github.nfalco79.jenkins.plugins.github.steps.dto;

import java.io.Serializable;
import java.net.URL;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.kohsuke.github.GHPullRequestCommitDetail;
import org.kohsuke.github.GitUser;

public final class GHCommitDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String sha;
    private final URL url;
    private final URL apiUrl;
    private final URL commentsUrl;
    private final Commit commit;
    private final List<CommitPointer> parents;

    public GHCommitDetail(GHPullRequestCommitDetail detail) {
        sha = detail.getSha();
        url = detail.getUrl();
        apiUrl = detail.getApiUrl();
        commentsUrl = detail.getCommentsUrl();
        commit = detail.getCommit() == null ? null : new Commit(detail.getCommit());
        parents = new ArrayList<>();
        for (GHPullRequestCommitDetail.CommitPointer parent : detail.getParents()) {
            parents.add(new CommitPointer(parent));
        }
    }

    public String getSha() {
        return sha;
    }

    public URL getUrl() {
        return url;
    }

    public URL getApiUrl() {
        return apiUrl;
    }

    public URL getCommentsUrl() {
        return commentsUrl;
    }

    public Commit getCommit() {
        return commit;
    }

    public CommitPointer[] getParents() {
        return parents.toArray(new CommitPointer[0]);
    }

    public static final class Commit implements Serializable {
        private static final long serialVersionUID = 1L;
        private final User author;
        private final User committer;
        private final String message;
        private final Integer commentCount;
        private final Tree tree;
        private final URL url;

        private Commit(GHPullRequestCommitDetail.Commit source) {
            author = source.getAuthor() == null ? null : new User(source.getAuthor());
            committer = source.getCommitter() == null ? null : new User(source.getCommitter());
            message = source.getMessage();
            commentCount = source.getCommentCount();
            tree = source.getTree() == null ? null : new Tree(source.getTree());
            url = source.getUrl();
        }

        public User getAuthor() {
            return author;
        }

        public User getCommitter() {
            return committer;
        }

        public String getMessage() {
            return message;
        }

        public Integer getCommentCount() {
            return commentCount;
        }

        public int getComment_count() {
            return commentCount;
        }

        public Tree getTree() {
            return tree;
        }

        public URL getUrl() {
            return url;
        }
    }

    public static final class User implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String name;
        private final String email;
        private final String username;
        private final Instant date;

        private User(GitUser source) {
            name = source.getName();
            email = source.getEmail();
            username = source.getUsername();
            date = source.getDate();
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getUsername() {
            return username;
        }

        public Instant getDate() {
            return date;
        }
    }

    public static final class CommitPointer implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String sha;
        private final URL url;
        private final URL htmlUrl;

        private CommitPointer(GHPullRequestCommitDetail.CommitPointer source) {
            sha = source.getSha();
            url = source.getUrl();
            htmlUrl = source.getHtmlUrl();
        }

        public String getSha() {
            return sha;
        }

        public URL getUrl() {
            return url;
        }

        public URL getHtmlUrl() {
            return htmlUrl;
        }

    }

    public static final class Tree implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String sha;
        private final URL url;

        private Tree(GHPullRequestCommitDetail.Tree source) {
            sha = source.getSha();
            url = source.getUrl();
        }

        public String getSha() {
            return sha;
        }

        public URL getUrl() {
            return url;
        }
    }
}
