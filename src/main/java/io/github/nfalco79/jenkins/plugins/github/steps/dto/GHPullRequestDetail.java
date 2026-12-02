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

import java.io.IOException;
import java.io.Serializable;
import java.net.URL;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.kohsuke.github.GHCommitPointer;
import org.kohsuke.github.GHIssueState;
import org.kohsuke.github.GHLabel;
import org.kohsuke.github.GHPullRequest;
import org.kohsuke.github.GHPullRequestCommitDetail;
import org.kohsuke.github.GHRepository;
import org.kohsuke.github.GHUser;

public final class GHPullRequestDetail implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int number;
    private final long id;
    private final String title;
    private final String body;
    private final GHIssueState state;
    private final URL url;
    private final URL htmlUrl;
    private final URL diffUrl;
    private final URL patchUrl;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final Instant closedAt;
    private final Instant mergedAt;
    private final boolean draft;
    private final boolean merged;
    private final int commits;
    private final int additions;
    private final int deletions;
    private final int changedFiles;
    private final int commentsCount;
    private final String mergeCommitSha;
    private final Boolean mergeable;
    private final String mergeableState;
    private final User user;
    private final User assignee;
    private final List<User> assignees;
    private final List<User> requestedReviewers;
    private final List<Label> labels;
    private final Branch base;
    private final Branch head;
    private final List<GHCommitDetail> commitDetails;

    public GHPullRequestDetail(GHPullRequest source) throws IOException {
        number = source.getNumber();
        id = source.getId();
        title = source.getTitle();
        body = source.getBody();
        state = source.getState();
        url = source.getUrl();
        htmlUrl = source.getHtmlUrl();
        diffUrl = source.getDiffUrl();
        patchUrl = source.getPatchUrl();
        createdAt = source.getCreatedAt();
        updatedAt = source.getUpdatedAt();
        closedAt = source.getClosedAt();
        mergedAt = source.getMergedAt();
        draft = source.isDraft();
        merged = source.isMerged();
        commits = source.getCommits();
        additions = source.getAdditions();
        deletions = source.getDeletions();
        changedFiles = source.getChangedFiles();
        commentsCount = source.getCommentsCount();
        mergeCommitSha = source.getMergeCommitSha();
        mergeable = source.getMergeable();
        mergeableState = source.getMergeableState();
        user = userOf(source.getUser());
        assignee = userOf(source.getAssignee());
        assignees = usersOf(source.getAssignees());
        requestedReviewers = usersOf(source.getRequestedReviewers());
        labels = new ArrayList<>();
        for (GHLabel label : source.getLabels()) {
            labels.add(new Label(label));
        }
        base = source.getBase() == null ? null : new Branch(source.getBase());
        head = source.getHead() == null ? null : new Branch(source.getHead());
        commitDetails = new ArrayList<>();
        for (GHPullRequestCommitDetail detail : source.listCommits()) {
            commitDetails.add(new GHCommitDetail(detail));
        }
    }

    private static User userOf(GHUser user) {
        return user == null ? null : new User(user);
    }

    private static List<User> usersOf(List<GHUser> users) {
        List<User> result = new ArrayList<>();
        for (GHUser user : users) {
            result.add(userOf(user));
        }
        return result;
    }

    public int getNumber() {
        return number;
    }
    public long getId() {
        return id;
    }
    public String getTitle() {
        return title;
    }
    public String getBody() {
        return body;
    }
    public GHIssueState getState() {
        return state;
    }
    public URL getUrl() {
        return url;
    }
    public URL getHtmlUrl() {
        return htmlUrl;
    }
    public URL getDiffUrl() {
        return diffUrl;
    }
    public URL getPatchUrl() {
        return patchUrl;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
    public Instant getUpdatedAt() {
        return updatedAt;
    }
    public Instant getClosedAt() {
        return closedAt;
    }
    public Instant getMergedAt() {
        return mergedAt;
    }
    public boolean isDraft() {
        return draft;
    }
    public boolean isMerged() {
        return merged;
    }
    public boolean isPullRequest() {
        return true;
    }
    public int getCommits() {
        return commits;
    }
    public int getAdditions() {
        return additions;
    }
    public int getDeletions() {
        return deletions;
    }
    public int getChangedFiles() {
        return changedFiles;
    }
    public int getCommentsCount() {
        return commentsCount;
    }
    public String getMergeCommitSha() {
        return mergeCommitSha;
    }
    public Boolean getMergeable() {
        return mergeable;
    }
    public String getMergeableState() {
        return mergeableState;
    }
    public User getUser() {
        return user;
    }
    public User getAssignee() {
        return assignee;
    }
    public List<User> getAssignees() {
        return new ArrayList<>(assignees);
    }
    public List<User> getRequestedReviewers() {
        return new ArrayList<>(requestedReviewers);
    }
    public List<Label> getLabels() {
        return new ArrayList<>(labels);
    }
    public Branch getBase() {
        return base;
    }
    public Branch getHead() {
        return head;
    }
    public List<GHCommitDetail> listCommits() {
        return new ArrayList<>(commitDetails);
    }

    public static final class User implements Serializable {
        private static final long serialVersionUID = 1L;
        private final long id;
        private final String login;
        private final String avatarUrl;
        private final URL htmlUrl;
        private final URL url;

        private User(GHUser source) {
            id = source.getId();
            login = source.getLogin();
            avatarUrl = source.getAvatarUrl();
            htmlUrl = source.getHtmlUrl();
            url = source.getUrl();
        }

        public long getId() {
            return id;
        }
        public String getLogin() {
            return login;
        }
        public String getAvatarUrl() {
            return avatarUrl;
        }
        public URL getHtmlUrl() {
            return htmlUrl;
        }
        public URL getUrl() {
            return url;
        }
    }

    public static final class Branch implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String label;
        private final String ref;
        private final String sha;
        private final User user;
        private final Repository repository;

        private Branch(GHCommitPointer source) {
            label = source.getLabel();
            ref = source.getRef();
            sha = source.getSha();
            user = userOf(source.getUser());
            repository = source.getRepository() == null ? null : new Repository(source.getRepository());
        }

        public String getLabel() {
            return label;
        }
        public String getRef() {
            return ref;
        }
        public String getSha() {
            return sha;
        }
        public User getUser() {
            return user;
        }
        public Repository getRepository() {
            return repository;
        }
    }

    public static final class Repository implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String name;
        private final String fullName;
        private final String defaultBranch;
        private final URL htmlUrl;
        private final URL url;

        private Repository(GHRepository source) {
            name = source.getName();
            fullName = source.getFullName();
            defaultBranch = source.getDefaultBranch();
            htmlUrl = source.getHtmlUrl();
            url = source.getUrl();
        }

        public String getName() {
            return name;
        }
        public String getFullName() {
            return fullName;
        }
        public String getDefaultBranch() {
            return defaultBranch;
        }
        public URL getHtmlUrl() {
            return htmlUrl;
        }
        public URL getUrl() {
            return url;
        }
    }

    public static final class Label implements Serializable {
        private static final long serialVersionUID = 1L;
        private final long id;
        private final String name;
        private final String color;
        private final String description;
        private final String url;
        private final boolean isDefault;

        private Label(GHLabel source) {
            id = source.getId();
            name = source.getName();
            color = source.getColor();
            description = source.getDescription();
            url = source.getUrl();
            isDefault = source.isDefault();
        }

        public long getId() {
            return id;
        }
        public String getName() {
            return name;
        }
        public String getColor() {
            return color;
        }
        public String getDescription() {
            return description;
        }
        public String getUrl() {
            return url;
        }
        public boolean isDefault() {
            return isDefault;
        }
    }
}
