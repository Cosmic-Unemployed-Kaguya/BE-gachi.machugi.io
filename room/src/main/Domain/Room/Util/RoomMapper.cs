using Room.Model.Entity;
using Room.Model.Dto.Req;
using Room.Model.Dto.Res;
using Common;
using StackExchange.Redis;

namespace Room.Util;

public static class RoomMapper
{
    //CreateRoomRequest -> ERoom
    public static ERoom ToEntity(this CreateRoomReq req)
    {
        return new ERoom(
            0, //초기화 시점에는 없는 값 idx 대충 아무거나 일단 박음
            req.hostIdx,//방장
            req.name, //이름
            req.maxOccupancy, //최대인원
            req.timeLimit, //제한 시간
            req.isPublic, //공개여부
            req.password, //비밀번호
            req.quizIdx //쓰는 퀴즈 식별자
        );
    }
    //ERoom -> RoomInfoResponse
    public static RoomInfoRes ToInfoResponse(this ERoom room)
    {
        return new RoomInfoRes(
            room.Idx,
            room.HostIdx,
            room.Name,
            room.MaxOccupancy,
            room.TimeLimit,
            room.IsPublic,
            room.QuizIdx
        );
    }
    //ERoom -> RoomSetInfoResponse
    public static RoomSetInfoRes ToSetInfoResponse(this ERoom room)
    {
        return new RoomSetInfoRes(
            room.PlayerSet
        );
    }
    //ERoom -> RoomResponse
    public static RoomRes ToRoomResponse(this ERoom room)
    {
        return new RoomRes(
            room.ToInfoResponse(),
            room.ToSetInfoResponse()
        );
    }
    //ERoom -> HashEntry[], 레디스에서 저장할 때 씀
    public static HashEntry[] ToHashArr(this ERoom room)
    {
        return [
            new("name", room.Name),
            new("host_idx", room.HostIdx),
            new("max_occupancy", room.MaxOccupancy),
            new("time_limit", room.TimeLimit),
            new("is_public", room.IsPublic.ToString().ToLower()),
            new("password", room.Password ?? ""),
            new("quiz_idx", room.QuizIdx),
        ];
    }
    //HashEntry[](이게 방 정보) + RedisValue[](이건 set) -> ERoom, 레디스에서 조회할 때 씀
    public static ERoom ToEntity(this HashEntry[] hashArr, long idx, RedisValue[]? playerIdArr)
    {
        ERoom room = new ERoom(
            idx,
            long.Parse(hashArr.GetValue("host_idx", "0")),
            hashArr.GetValue("name", ""),
            int.Parse(hashArr.GetValue("max_occupancy", "1")),
            long.Parse(hashArr.GetValue("time_limit", "600")),
            bool.Parse(hashArr.GetValue("is_public", "true")),
            hashArr.GetValue("password", ""),
            long.Parse(hashArr.GetValue("quiz_idx", "0"))
        );
        if (playerIdArr != null)
        {
            room.PlayerSet = playerIdArr
            .Where(id => !id.IsNull)
            .Select(id => (long)id).ToHashSet();
        }
        return room;
    }
}