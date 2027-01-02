export interface GroupMember {
    userUuid: string
    username: string
    groupRole: 'PLAYER' | 'GM'
}

export interface GameGroup {
    uuid: string
    groupName: string
    groupMemberLimit: number
    description: string | null
    time: string | null
    timezone: string
    day: string[]
    gameFrequency: string
    mode: 'ONLINE' | 'IN_PERSON'
    location: string | null
    gameSystemId: number
    gameSystemName: string
    ownerUuid: string
    ownerUsername: string
    members: GroupMember[]
}

export interface Page<T> {
    content: T[]
    page: {
        size: number
        number: number
        totalElements: number
        totalPages: number
    }
}