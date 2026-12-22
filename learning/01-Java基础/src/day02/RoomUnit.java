package day02;

// 一个独立的物理隔间。编号只在所属房间内唯一。
public final class RoomUnit {
    private final int unitNo;

    // 由同包的 Room 创建，外部只能读取编号。
    RoomUnit(int unitNo) {
        if (unitNo < 1 || unitNo > 6) {
            throw new IllegalArgumentException("隔间号必须在 1 到 6 之间");
        }
        this.unitNo = unitNo;
    }

    public int getUnitNo() {
        return unitNo;
    }
}
