using System.Linq;
using Room.Model.Dto.Req;
using Room.Model.Dto.Res;
using GrpcRoom = Room.Service.Proto;

namespace Room.Util;

public static class RoomGrpcMapper
{
    //gRPC Request -> 기존 DTO 변환
    // 방 생성 요청 변환
    //optional 하면 Has어쩌구저쩌구가 생기는데 그걸로 있는지 확인하고 삼항으로 때려박으면 됨.
    public static CreateRoomReq ToNativeRequest(this GrpcRoom.GrpcCreateRoomRequest req)
    {
        return new CreateRoomReq(
            req.Name,
            req.MaxOccupancy,
            req.TimeLimit,
            req.IsPublic,
            req.HasPassword ? req.Password : null,
            req.QuizIdx,
            req.HostIdx
        );
    }

    //방 정보 수정 요청 변환
    public static UpdateRoomReq ToNativeRequest(this GrpcRoom.GrpcUpdateRoomRequest req)
    {
        return new UpdateRoomReq(
            req.Name,
            req.HasMaxOccupancy ? req.MaxOccupancy : 0,
            req.HasTimeLimit ? req.TimeLimit : 0,
            req.HasIsPublic ? req.IsPublic : true,
            req.HasPassword ? req.Password : null,
            req.HasQuizIdx ? req.QuizIdx : 0,
            req.HasHostId ? req.HostId : 0
        );
    }

    //플레이어 추가/제거 요청 변환
    public static UpdateSetReq ToNativeRequest(this GrpcRoom.GrpcUpdateSetRequest req)
    {
        return new UpdateSetReq(
            req.PlayerIdx
        );
    }
    //기존 Response -> gRPC Response 변환

    //RoomInfoResponse -> GrpcRoomInfoResponse
    public static GrpcRoom.GrpcRoomInfoResponse ToGrpcResponse(this RoomInfoRes res)
    {
        return new GrpcRoom.GrpcRoomInfoResponse
        {
            Idx = res.Idx,
            HostIdx = res.hostIdx,
            Name = res.name,
            MaxOccupancy = res.maxOccupancy,
            TimeLimit = res.timeLimit,
            IsPublic = res.isPublic,
            QuizIdx = res.quizIdx
        };
    }

    //RoomSetInfoResponse -> GrpcRoomSetInfoResponse
    //이건 몰라서 gpt짱의 도움을 받음
    public static GrpcRoom.GrpcRoomSetInfoResponse ToGrpcResponse(this RoomSetInfoRes res)
    {
        var grpcRes = new GrpcRoom.GrpcRoomSetInfoResponse();
        if (res.PlayerSet != null)
        {
            // repeated 필드는 읽기 전용이므로 AddRange로 기존 HashSet 데이터를 밀어 넣습니다.
            grpcRes.PlayerSet.AddRange(res.PlayerSet);
        }
        return grpcRes;
    }

    //RoomResponse -> GrpcRoomResponse
    public static GrpcRoom.GrpcRoomResponse ToGrpcResponse(this RoomRes res)
    {
        return new GrpcRoom.GrpcRoomResponse
        {
            // 기존 객체 내부의 구성품들을 위에서 만든 매퍼로 각각 변환해 결합합니다.
            RoomInfo = res.roomInfo.ToGrpcResponse(),
            RoomSetInfo = res.setInfo.ToGrpcResponse()
        };
    }

    //RoomInfoResponse -> InnerRoomInfoResponse
    public static GrpcRoom.InnerRoomInfoResponse ToInnerResponse(this RoomInfoRes res)
    {
        return new GrpcRoom.InnerRoomInfoResponse
        {
            Idx = res.Idx,
            HostIdx = res.hostIdx,
            Name = res.name,
            MaxOccupancy = res.maxOccupancy,
            TimeLimit = res.timeLimit,
            IsPublic = res.isPublic,
            QuizIdx = res.quizIdx
        };
    }
}