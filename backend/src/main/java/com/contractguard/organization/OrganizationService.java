package com.contractguard.organization;

import com.contractguard.common.exception.ApiException;
import com.contractguard.users.UserAccount;
import com.contractguard.users.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

import static com.contractguard.organization.OrganizationDtos.*;

@Service
public class OrganizationService {
    private final OrganizationRepository organizations;
    private final OrganizationMemberRepository members;
    private final UserRepository users;
    private final OrganizationAccessService access;

    public OrganizationService(OrganizationRepository organizations, OrganizationMemberRepository members,
                               UserRepository users, OrganizationAccessService access) {
        this.organizations = organizations; this.members = members; this.users = users; this.access = access;
    }

    @Transactional
    public OrganizationDto create(Long userId, CreateOrganizationRequest request) {
        Organization org = organizations.save(new Organization(request.name().trim(), clean(request.description())));
        OrganizationMember membership = members.save(new OrganizationMember(org,
                users.getReferenceById(userId), OrganizationRole.OWNER));
        return dto(membership);
    }

    @Transactional(readOnly = true)
    public List<OrganizationDto> list(Long userId) {
        return members.findByUserIdOrderByCreatedAt(userId).stream().map(this::dto).toList();
    }

    @Transactional(readOnly = true)
    public OrganizationDto get(Long userId, Long organizationId) {
        OrganizationMember membership = access.requireMembership(organizationId, userId);
        return dto(membership);
    }

    @Transactional
    public OrganizationDto update(Long userId, Long organizationId, UpdateOrganizationRequest request) {
        access.requireRole(organizationId, userId, OrganizationRole.OWNER, OrganizationRole.ADMIN);
        Organization org = organizations.findById(organizationId).orElseThrow(() -> ApiException.notFound("Organization"));
        org.update(request.name().trim(), clean(request.description()));
        OrganizationMember membership = members.findByOrganizationIdAndUserId(organizationId, userId)
                .orElseThrow(ApiException::forbidden);
        return dto(membership);
    }

    @Transactional(readOnly = true)
    public List<MemberDto> listMembers(Long userId, Long organizationId) {
        access.requireMembership(organizationId, userId);
        return members.findByOrganizationIdOrderByCreatedAt(organizationId).stream()
                .map(m -> new MemberDto(m.getUser().getId(), m.getUser().getFullName(), m.getUser().getEmail(),
                        m.getRole(), m.getCreatedAt())).toList();
    }

    @Transactional
    public MemberDto addMember(Long actorId, Long organizationId, AddMemberRequest request) {
        OrganizationMember actor = access.requireMembership(organizationId, actorId);
        if (actor.getRole() != OrganizationRole.OWNER) throw access.ownerRequired();
        if (request.role() == OrganizationRole.OWNER) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_MEMBER_ROLE", "An organization cannot assign another owner through member creation");
        }
        UserAccount user = users.findByEmail(request.email().trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> ApiException.notFound("User"));
        if (members.existsByOrganizationIdAndUserId(organizationId, user.getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "MEMBER_ALREADY_EXISTS", "This user is already an organization member");
        }
        OrganizationMember member = members.save(new OrganizationMember(actor.getOrganization(), user, request.role()));
        return new MemberDto(user.getId(), user.getFullName(), user.getEmail(), member.getRole(), member.getCreatedAt());
    }

    @Transactional
    public void removeMember(Long actorId, Long organizationId, Long userId) {
        OrganizationMember actor = access.requireMembership(organizationId, actorId);
        if (actor.getRole() != OrganizationRole.OWNER) throw access.ownerRequired();
        OrganizationMember target = members.findByOrganizationIdAndUserId(organizationId, userId)
                .orElseThrow(() -> ApiException.notFound("Organization member"));
        if (target.getRole() == OrganizationRole.OWNER) {
            throw new ApiException(HttpStatus.CONFLICT, "OWNER_CANNOT_BE_REMOVED", "Transfer ownership before removing the organization owner");
        }
        members.delete(target);
    }

    private OrganizationDto dto(OrganizationMember m) {
        Organization org = m.getOrganization();
        return new OrganizationDto(org.getId(), org.getName(), org.getDescription(), m.getRole(), org.getCreatedAt());
    }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
