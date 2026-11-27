using System.ComponentModel.DataAnnotations;

namespace Room.Model.Dto.Req;

public record UpdateSetReq(
    [Required]
    long playerIdx
)
{ }