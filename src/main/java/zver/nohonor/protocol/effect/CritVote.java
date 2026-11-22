package zver.nohonor.protocol.effect;

//Голос эффекта протокола о критическом ударе (ProtocolEffect.criticalVote).
//  NONE  - без мнения (как в ванили)
//  FORCE - сделать удар критическим, даже если ваниль так не считает
//  DENY  - запретить критический удар: сильнее любого FORCE и сильнее ванильного крита
public enum CritVote {
    NONE,
    FORCE,
    DENY
}
