namespace Room.Model.Dto.Res;

public record RoomInfoRes(
    long Idx,
    long hostIdx,
    string name,
    int maxOccupancy,
    long timeLimit,
    bool isPublic,
    long quizIdx
)
{ }