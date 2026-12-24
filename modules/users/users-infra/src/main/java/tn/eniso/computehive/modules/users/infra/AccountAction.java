
package tn.eniso.computehive.modules.users.infra;

public enum AccountAction {

    APPROVE(UserStatus.PENDING, UserStatus.ACTIVE),
    REJECT(UserStatus.PENDING, UserStatus.REJECTED),
    BLOCK(UserStatus.ACTIVE, UserStatus.BLOCKED),
    UNBLOCK(UserStatus.BLOCKED, UserStatus.ACTIVE);

    private final UserStatus from;
    private final UserStatus to;

    AccountAction(UserStatus from, UserStatus to) {
        this.from = from;
        this.to = to;
    }

    public UserStatus from() {
        return from;
    }

    public UserStatus to() {
        return to;
    }
}
