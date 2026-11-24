package com.coworkhub.persistence.entity;

/** Estado de un miembro. Un miembro SUSPENDED sigue existiendo, pero no puede reservar (RN-05). */
public enum MemberStatus {
    ACTIVE,
    SUSPENDED
}
