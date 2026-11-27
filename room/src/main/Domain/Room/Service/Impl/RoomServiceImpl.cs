using Room.Model.Dto.Req;
using Room.Model.Dto.Res;
using Room.Model.Entity;
using Room.Repository;
using Room.Util;
using Chat.Service.Proto;

namespace Room.Service;

public class RoomServiceImpl : RoomService
{
    private readonly RoomRedis _roomRedis;
    //chat 클라
    private readonly ChatGrpcManager.ChatGrpcManagerClient _chatGrpcClient;
    //생성자
    public RoomServiceImpl(RoomRedis roomRedis, ChatGrpcManager.ChatGrpcManagerClient chatGrpcClient)
    {
        _roomRedis = roomRedis;
        _chatGrpcClient = chatGrpcClient;
    }
    //방 만들기
    public async Task<RoomInfoRes> CreateRoom(CreateRoomReq req)
    {
        ERoom? room = await _roomRedis.CreateRoomAsync(req.ToEntity());
        if (room == null) //일단 이런 류의 예외처리는 나중에 공요 예외처리기 만들 듯
        {
            throw new Exception("create room fail");
        }
        return room.ToInfoResponse();
    }
    //방 정보 찾기 함수, RoomResponse = RoomInfoResponse + RoomSetInfoResponse
    public async Task<RoomRes> FindRoom(long roomIdx)
    {
        ERoom? room = await _roomRedis.FindRoomByIdxAsync(roomIdx);
        if (room == null)
        {
            throw new Exception("room is not found");
        }
        return room.ToRoomResponse();
    }
    //이건 방 정보만 찾는 거
    public async Task<RoomInfoRes> FindRoomInfo(long roomIdx)
    {
        ERoom? room = await _roomRedis.FindRoomByIdxAsync(roomIdx);
        if (room == null)
        {
            throw new Exception("room is not found");
        }
        return room.ToInfoResponse();
    }
    //이건 방의 set 정보 = 현재 방의 플레이어들 목록 가져오기
    public async Task<RoomSetInfoRes> FindSetInfo(long roomIdx)
    {
        ERoom? room = await _roomRedis.FindRoomByIdxAsync(roomIdx);
        if (room == null)
        {
            throw new Exception("room is not found");
        }
        return room.ToSetInfoResponse();
    }
    //방 정보 수정
    public async Task<RoomInfoRes> UpdateRoomInfo(long roomIdx, UpdateRoomReq req)
    {
        ERoom? updatedroom = await _roomRedis.UpdateRoomByIdxAsync(roomIdx, room =>
        {
            room.UpdateInfo(req);
        });
        if (updatedroom == null)
        {
            throw new Exception("room is not found");
        }
        return updatedroom.ToInfoResponse();
    }

    //플레이어 추가 (chat에 직접 알림)

    public async Task<bool> AddPlayerToRoom(long roomIdx, UpdateSetReq req)
    {
        //레디스에 플레이어 추가
        bool isSuccess = await _roomRedis.AddPlayerToRoomAsync(roomIdx, req.playerIdx);
        if (!isSuccess)
        {
            return false;
        }

        //레디스 추가 성공 시 Chat 서버로 예약 요청
        var reserveRequest = new GrpcReserveRoomRequest
        {
            RoomId = roomIdx.ToString(),
            UserIdx = req.playerIdx.ToString()
        };

        try
        {
            var chatResponse = await _chatGrpcClient.ReserveRoomAsync(reserveRequest);
            return chatResponse.IsSuccess;
        }
        catch (Exception ex)
        {
            Console.WriteLine($"Chat gRPC 예약 통신 실패:{ex.Message}");
            return false;
        }
    }

    //플레이어 추가 (티켓 발급 방식)
    public async Task<string> AddPlayerWithTicket(long roomIdx, UpdateSetReq req)
    {
        // 1. 레디스에 플레이어 추가
        bool isSuccess = await _roomRedis.AddPlayerToRoomAsync(roomIdx, req.playerIdx);
        if (!isSuccess)
        {
            throw new Exception("redis connect error");
        }
        // 2. 티켓용 UUID 생성 
        string ticketUuid = Guid.NewGuid().ToString();

        // 3. 레디스에 티켓 정보 저장
        bool isTicketCreated = await _roomRedis.CreateEnterTicketAsync(ticketUuid, roomIdx, req.playerIdx);

        if (!isTicketCreated)
        {
            // @TODO 티켓 생성 실패 시 롤백처리 필요
            throw new Exception("redis connect error");
        }

        // 4. uuid 반환
        return ticketUuid;
    }
    //플레이어 제거
    public Task<bool> RemovePlayerFromRoom(long roomIdx, UpdateSetReq req)
    {
        return _roomRedis.RemovePlayerFromRoomAsync(roomIdx, req.playerIdx);
    }
    //방 삭제
    public Task<bool> DeleteRoom(long roomIdx)
    {
        return _roomRedis.DeleteRoomByIdxAsync(roomIdx);
    }
}