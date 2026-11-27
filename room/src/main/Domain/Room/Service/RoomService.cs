using Room.Model.Dto.Req;
using Room.Model.Dto.Res;

namespace Room.Service;
/*
여기서 인터페이스-실체화 하는 이유
1.읽기 편하려고
2.테스트할 때 인터페이스 없으면 귀찮다고 함 
*/
public interface RoomService
{
    public Task<RoomInfoRes> CreateRoom(CreateRoomReq req);
    public Task<RoomRes> FindRoom(long roomIdx);
    public Task<RoomInfoRes> FindRoomInfo(long roomIdx);
    public Task<RoomSetInfoRes> FindSetInfo(long roomIdx);
    public Task<RoomInfoRes> UpdateRoomInfo(long roomIdx, UpdateRoomReq req);
    public Task<bool> AddPlayerToRoom(long roomIdx, UpdateSetReq req);
    public Task<string> AddPlayerWithTicket(long roomIdx, UpdateSetReq req);

    public Task<bool> RemovePlayerFromRoom(long roomIdx, UpdateSetReq req);
    public Task<bool> DeleteRoom(long roomIdx);
}

