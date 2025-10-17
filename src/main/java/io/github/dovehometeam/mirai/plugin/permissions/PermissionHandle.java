package io.github.dovehometeam.mirai.plugin.permissions;

import kotlin.Lazy;
import kotlin.LazyKt;
import net.mamoe.mirai.console.permission.*;
import net.mamoe.mirai.contact.Group;
import net.mamoe.mirai.contact.Member;
import net.mamoe.mirai.contact.User;

import java.util.function.Supplier;

/**
 * @author baka4n
 * @code @Date 2025/10/17 13:06:47
 */
public class PermissionHandle implements Supplier<Permission> {
    final Lazy<Permission> permission;

    public PermissionHandle(Supplier<Permission> permission) {
        this.permission = LazyKt.lazy(permission::get);
    }

    public PermissionHandle(PermissionId id, String message, Permission parent) {
        this.permission = LazyKt.lazy(() -> {
            try {
                return PermissionService.getInstance().register(
                        id, message, parent);
            } catch (PermissionRegistryConflictException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public boolean hasCustomPermission(User usr) {
        PermitteeId pid;
        if (usr instanceof Member) {
            pid = new AbstractPermitteeId.ExactMember(((Member) usr).getGroup().getId(), usr.getId());
        } else {
            pid = new AbstractPermitteeId.ExactUser(usr.getId());
        }
        return PermissionService.hasPermission(pid, permission.getValue());
    }

    @Override
    public Permission get() {
        return permission.getValue();
    }
}
