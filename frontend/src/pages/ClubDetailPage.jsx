// =====================================================================
// ClubDetailPage.jsx : 07 모임 상세 — 기본 (주소 /club/모임번호)
// [추가]2026.12.25권성애
//   GET /api/club/{clubId} — 403 멤버 아님 / 404 모임 없음
//   다가오는 일정 · 참석은 10번
// [추가]2026.12.25권성애 10번 다가오는 일정 칸 — GET /api/club/{clubId}/schedule
//   오늘 이후 일정만 날짜순 (안내 글자로 화면에도 알려 줌), [참석하기] / [참석 취소], 참석 인원을 누르면 이름 펼침,
//   만든 사람 · 모임장에게 [삭제]
// [추가]2026.12.25권성애 디자인 정리 (B안 + C1)
//   초대 링크는 처음에 닫힘(펼치기 ▼) / 제목 "[모임명] 다가오는 일정" / 안내 상자 안에 [+ 일정 만들기]
//   참석 전 [참석하기] 하나, 참석 후 "✓ 참석했어요" + 참석 취소(글자, 확인 창) / 삭제는 카드 오른쪽 위 ⋯ 메뉴
//   404 = 그 사이 일정이 지워짐 → "이미 지워진 일정이에요"
// [추가]2026.12.26권성애 11번 — 이 모임 알림 켜기 · 끄기 스위치 (PATCH /api/club/{clubId}/alarm, 멤버 누구나 자기 것만)
// [추가]2026.12.25권성애 06-1 모임장에게 초대 링크 칸 — 링크 글자 + [링크 복사] + (휴대폰만) [공유하기] + [다시 만들기]
// =====================================================================
import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { typeLabel, daysLabel, dateLabel, timeLabel } from "../clubLabel.js";
import { typeLabel, daysLabel, dateLabel, timeLabel } from "../clubLabel.js";
// [추가]2026.12.27권성애 아래 탭 바 (제목 줄 오른쪽 "홈" 대신)
import TabBar from "../TabBar.jsx";

export default function ClubDetailPage() {
  // 주소 /club/3 의 3
  const { clubId } = useParams();
  const [club, setClub] = useState(null);
  const [message, setMessage] = useState("불러오는 중…");
  // [추가]2026.12.25권성애 초대 버튼 아래 안내 글자 (복사했어요 등)
  const [inviteMessage, setInviteMessage] = useState("");
  // [추가]2026.12.25권성애 다가오는 일정 목록 · 일정 칸 안내 글자 · 이름을 펼친 일정 번호
  const [schedules, setSchedules] = useState([]);
  const [scheduleMessage, setScheduleMessage] = useState("");
  const [openScheduleId, setOpenScheduleId] = useState(null);
  // [추가]2026.12.25권성애 초대 링크 칸이 열려 있는지 (처음에는 닫힘)
  const [inviteOpen, setInviteOpen] = useState(false);
  // [추가]2026.12.25권성애 ⋯ 메뉴가 열린 일정 번호 (없으면 null)
  const [menuScheduleId, setMenuScheduleId] = useState(null);

  useEffect(() => {
    async function loadClub() {
      try {
        const resp = await fetch("/api/club/" + clubId);
        if (resp.status === 403) {
          throw new Error("이 모임의 멤버만 볼 수 있어요");
        }
        if (resp.status === 404) {
          throw new Error("없는 모임이에요");
        }
        if (!resp.ok) {
          throw new Error("모임을 불러오지 못했어요 (" + resp.status + ")");
        }
        setClub(await resp.json());
        setMessage("");
      } catch (e) {
        setMessage(e.message);
      }
    }
    loadClub();
    // [추가]2026.12.25권성애 모임 정보와 같이 일정도 불러오기
    loadSchedules();
  }, [clubId]);

  // [추가]2026.12.25권성애 다가오는 일정 불러오기 (참석 · 취소 · 삭제 뒤에도 다시 불러서 인원을 맞춤)
  async function loadSchedules() {
    const resp = await fetch("/api/club/" + clubId + "/schedule");
    if (!resp.ok) {
      // 403 · 404 는 위 모임 안내 글자로 이미 보이므로 일정 칸은 비워 둠
      setSchedules([]);
      return;
    }
    setSchedules(await resp.json());
  }

  // [추가]2026.12.26권성애 이 모임 알림 스위치 — 누르면 반대로 바꿔 저장 → 성공하면 화면 값도 바꿈
  async function handleToggleAlarm() {
    const next = !club.myAlarmOn;
    const resp = await fetch("/api/club/" + clubId + "/alarm", {
      method: "PATCH",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ alarmOn: next }),
    });
    if (!resp.ok) {
      window.alert("알림 설정을 바꾸지 못했어요 (" + resp.status + ")");
      return;
    }
    // club 의 다른 값은 그대로 두고 myAlarmOn 만 바꿈
    setClub({ ...club, myAlarmOn: next });
  }

  // [추가]2026.12.25권성애 오류 글자는 3초 뒤 자동으로 지움
  useEffect(() => {
    if (scheduleMessage === "") {
      return;
    }
    const timer = setTimeout(() => setScheduleMessage(""), 3000);
    // 3초 안에 다른 오류가 오면 앞 타이머를 취소하고 새로 3초
    return () => clearTimeout(timer);
  }, [scheduleMessage]);

  // [추가]2026.12.25권성애 [참석하기] — 참석(POST)만. 취소는 handleCancelAttend
  //   성공하면 안내 없음 (카드가 "✓ 참석했어요"로 바뀜) / 404 는 알림 창 / 그 밖의 오류는 빨간 글자 3초
  async function handleAttend(schedule) {
    const resp = await fetch(
      "/api/schedule/" + schedule.scheduleId + "/attendance",
      { method: "POST" },
    );
    if (resp.status === 404) {
      // 그 사이 만든 사람 · 모임장이 일정을 지운 경우 — 카드가 갑자기 사라지므로 알림 창으로 꼭 보여 줌
      window.alert("이미 지워진 일정이에요");
    } else if (resp.status === 400) {
      setScheduleMessage("이미 시작한 일정이라 참석할 수 없어요");
    } else if (resp.status === 409) {
      setScheduleMessage("이미 참석했어요");
    } else if (!resp.ok) {
      setScheduleMessage("참석하지 못했어요 (" + resp.status + ")");
    }
    loadSchedules();
  }

  // [추가]2026.12.25권성애 참석 취소 — 확인 창 → DELETE (실수로 눌러도 바로 취소되지 않게)
  async function handleCancelAttend(schedule) {
    if (
      !window.confirm(
        dateLabel(schedule.scheduleDate) +
          " " +
          timeLabel(schedule.startTime) +
          " 일정 참석을 취소할까요?",
      )
    ) {
      return;
    }
    const resp = await fetch(
      "/api/schedule/" + schedule.scheduleId + "/attendance",
      { method: "DELETE" },
    );
    if (resp.status === 404) {
      window.alert("이미 지워진 일정이에요");
    } else if (resp.status === 400) {
      setScheduleMessage("이미 시작한 일정이라 참석을 취소할 수 없어요");
    } else if (!resp.ok) {
      setScheduleMessage("취소하지 못했어요 (" + resp.status + ")");
    }
    loadSchedules();
  }

  // [추가]2026.12.25권성애 일정 삭제 (만든 사람 · 모임장) — 참석 기록도 같이 지워짐
  async function handleDeleteSchedule(schedule) {
    // ⋯ 메뉴 닫기
    setMenuScheduleId(null);
    if (
      !window.confirm(
        dateLabel(schedule.scheduleDate) +
          " " +
          timeLabel(schedule.startTime) +
          " 일정을 지울까요? 참석 기록도 같이 지워져요",
      )
    ) {
      return;
    }
    const resp = await fetch("/api/schedule/" + schedule.scheduleId, {
      method: "DELETE",
    });
    if (resp.status === 404) {
      // 다른 사람(만든 사람 · 모임장)이 먼저 지움
      window.alert("이미 지워진 일정이에요");
    } else if (!resp.ok) {
      setScheduleMessage("지우지 못했어요 (" + resp.status + ")");
    }
    loadSchedules();
  }

  // [추가]2026.12.25권성애 [공유하기]는 휴대폰에서만 — navigator.share 는 PC 크롬에도 있어서 휴대폰 이름(userAgent)도 같이 봄
  const canShare =
    !!navigator.share && /Android|iPhone|iPad/i.test(navigator.userAgent);

  // [추가]2026.12.25권성애 초대 링크 주소 (모임장일 때만 inviteCode 가 옴)
  const inviteUrl =
    club && club.inviteCode
      ? window.location.origin + "/invite/" + club.inviteCode
      : "";

  // [추가]2026.12.25권성애 [링크 복사] — 공유 창 없이 클립보드에 바로
  //   클립보드가 막혀 있으면(오래된 브라우저 등) 링크 글자를 선택해 두고 Ctrl+C 안내
  async function handleCopyInvite() {
    try {
      await navigator.clipboard.writeText(inviteUrl);
      setInviteMessage(
        "초대 링크를 복사했어요. 카톡 등에 붙여 넣어 보내 주세요",
      );
    } catch (e) {
      document.getElementById("invite-url").select();
      setInviteMessage(
        "링크를 선택해 두었어요. Ctrl+C(휴대폰은 길게 눌러 복사)로 복사해 주세요",
      );
    }
  }

  // [추가]2026.12.25권성애 [공유하기] (휴대폰) — 휴대폰 공유 창(카톡 · 문자 등)
  async function handleShareInvite() {
    try {
      await navigator.share({
        title: "moim-haru 모임 초대",
        text: club.name + " 모임에 초대해요",
        url: inviteUrl,
      });
      setInviteMessage("");
    } catch (e) {
      // 공유 창을 그냥 닫으면 AbortError — 오류로 보지 않음
      if (e.name !== "AbortError") {
        setInviteMessage("공유하지 못했어요. [링크 복사]로 보내 주세요");
      }
    }
  }

  // [추가]2026.12.25권성애 초대 링크 다시 만들기 — 옛 링크는 더 이상 가입 안 됨
  async function handleRenewInvite() {
    if (
      !window.confirm(
        "새 링크를 만들면 지금까지 보낸 링크로는 가입할 수 없어요. 바꿀까요?",
      )
    ) {
      return;
    }
    const resp = await fetch("/api/club/" + clubId + "/invite-code", {
      method: "POST",
    });
    if (!resp.ok) {
      setInviteMessage("바꾸지 못했어요 (" + resp.status + ")");
      return;
    }
    const data = await resp.json();
    // 화면의 club 안 inviteCode 만 새 값으로
    setClub({ ...club, inviteCode: data.inviteCode });
    setInviteMessage("새 초대 링크를 만들었어요");
  }

  return (
    // [추가]2026.12.27권성애 page-tab = 아래 탭 바 여백
    <main className="page page-left page-tab">
      <div className="topbar">
        <Link to="/club" className="back-link">
          ‹ 내 모임
        </Link>
        <h1 className="page-title">{club ? club.name : "모임"}</h1>
        {/* [추가]2026.12.27권성애 제목 줄 오른쪽 "홈"은 삭제 — 아래 탭 바의 "홈"으로 */}
      </div>

      {message && <p className="message">{message}</p>}

      {club && (
        <>
          <div className="card card-left">
            <div className="club-info">
              {typeLabel(club.clubType)} · {daysLabel(club.regularDays)}
              {club.myRole === "LEADER" && (
                <span className="badge">모임장</span>
              )}
            </div>
            {club.description && (
              <p className="club-description">{club.description}</p>
            )}
            {/* [추가]2026.12.26권성애 이 모임 알림 스위치 (새 일정 · 참석 · 일정 취소 알림을 이 모임만 끄기) */}
            <div className="alarm-row">
              <span className="alarm-label">이 모임 알림</span>
              <button
                type="button"
                role="switch"
                aria-checked={club.myAlarmOn}
                className={
                  club.myAlarmOn
                    ? "alarm-switch alarm-switch-on"
                    : "alarm-switch"
                }
                onClick={handleToggleAlarm}
              >
                <span className="alarm-switch-dot"></span>
              </button>
              <span className="alarm-state">
                {club.myAlarmOn ? "켜짐" : "꺼짐"}
              </span>
            </div>
          </div>

          {/* [추가]2026.12.25권성애 초대 코드는 모임장에게만 옴 → 모임장에게만 초대 버튼 */}
          {club.inviteCode && (
            // [추가]2026.12.25권성애 우리가 그린 초대 링크 칸 (PC 에서도 윈도우 공유 창 없이)
            <div className="card card-left invite-box">
              {/* [추가]2026.12.25권성애 초대 링크 줄 — 누르면 열고 닫기 (처음에는 닫힘) */}
              <button
                type="button"
                className="invite-toggle"
                onClick={() => setInviteOpen(!inviteOpen)}
              >
                <span className="field-label invite-toggle-label">
                  초대 링크
                </span>
                <span className="invite-toggle-text">
                  {inviteOpen ? "접기 ▲" : "펼치기 ▼"}
                </span>
              </button>
              {/* [추가]2026.12.25권성애 열렸을 때만 링크 칸 · 버튼 */}
              {inviteOpen && (
                <>
                  {/* readOnly: 고칠 수는 없고 선택 · 복사만 / 누르면 전체 선택 */}
                  <input
                    id="invite-url"
                    className="input invite-url"
                    value={inviteUrl}
                    readOnly
                    onFocus={(e) => e.target.select()}
                  />
                  <div className="invite-buttons">
                    <button
                      className="button button-primary"
                      onClick={handleCopyInvite}
                    >
                      링크 복사
                    </button>
                    {canShare && (
                      <button className="button" onClick={handleShareInvite}>
                        공유하기
                      </button>
                    )}
                  </div>
                  <button
                    className="button button-text"
                    onClick={handleRenewInvite}
                  >
                    초대 링크 다시 만들기
                  </button>
                  {inviteMessage && <p className="hint">{inviteMessage}</p>}
                </>
              )}
            </div>
          )}

          {/* [추가]2026.12.25권성애 다가오는 일정 칸 — 제목 "[모임명] 다가오는 일정" */}
          <h2 className="section-title">[{club.name}] 다가오는 일정</h2>
          {/* 안내 상자: 오늘 이후만 보인다는 것 + 정기 요일도 일정을 만들어야 한다는 것 + [+ 일정 만들기] */}
          <div className="notice">
            <p className="notice-text">
              오늘 이후 일정만 날짜순으로 보여요. 지난 날의 일정은 목록에서
              사라져요
            </p>
            <p className="notice-text">
              정기 요일 모임도 날마다 일정을 만들어야 참석할 수 있어요
            </p>
            <Link
              to={"/club/" + clubId + "/schedule/new"}
              className="button notice-button"
            >
              + 일정 만들기
            </Link>
          </div>
          {/* [추가]2026.12.25권성애 오류만 빨간 글자로 (3초 뒤 자동으로 사라짐) */}
          {scheduleMessage && <p className="error">{scheduleMessage}</p>}

          {schedules.length === 0 && (
            <div className="card card-left">
              <p className="empty-text">
                다가오는 일정이 없어요. [+ 일정 만들기]로 첫 일정을 만들어
                보세요
              </p>
            </div>
          )}

          {schedules.map((s) => (
            <div key={s.scheduleId} className="card card-left schedule-card">
              {/* ⋯ 메뉴 — 만든 사람 · 모임장에게만 */}
              {s.canDelete && (
                <button
                  type="button"
                  className="card-menu"
                  aria-label="일정 메뉴"
                  onClick={() =>
                    setMenuScheduleId(
                      menuScheduleId === s.scheduleId ? null : s.scheduleId,
                    )
                  }
                >
                  ⋯
                </button>
              )}
              {menuScheduleId === s.scheduleId && (
                <div className="card-menu-list">
                  <button
                    type="button"
                    className="card-menu-delete"
                    onClick={() => handleDeleteSchedule(s)}
                  >
                    일정 삭제
                  </button>
                </div>
              )}

              <div className="schedule-when">
                {dateLabel(s.scheduleDate)} {timeLabel(s.startTime)}
                {/* 오늘 일정인데 시간이 이미 지난 경우 */}
                {s.past && <span className="badge badge-gray">지난 일정</span>}
              </div>
              <div className="schedule-place">{s.place}</div>
              {s.memo && <div className="schedule-memo">{s.memo}</div>}
              <div className="schedule-by">만든 사람 {s.createdByNickname}</div>

              {/* 참석 줄: 참석 전 [참석하기] / 참석 후 "✓ 참석했어요" … 참석 취소 (점 없이 간격만) */}
              <div
                className={
                  s.attended ? "attend-row attend-row-line" : "attend-row"
                }
              >
                {!s.attended && !s.past && (
                  <button
                    type="button"
                    className="button button-primary attend-button"
                    onClick={() => handleAttend(s)}
                  >
                    참석하기
                  </button>
                )}
                {s.attended && (
                  <span className="attend-done">✓ 참석했어요</span>
                )}
                {/* 지난 일정인데 참석하지 않은 경우: 빈 자리로 인원을 오른쪽에 */}
                {!s.attended && s.past && <span className="attend-done"></span>}

                {/* 참석 인원 — 누르면 이름 펼치기 · 접기 */}
                <button
                  type="button"
                  className="attend-count"
                  onClick={() =>
                    setOpenScheduleId(
                      openScheduleId === s.scheduleId ? null : s.scheduleId,
                    )
                  }
                >
                  참석 {s.attendCount} / {s.memberCount}명{" "}
                  {openScheduleId === s.scheduleId ? "▲" : "▼"}
                </button>

                {/* 참석 취소는 일정 시작 전까지만 */}
                {s.attended && !s.past && (
                  <button
                    type="button"
                    className="attend-cancel"
                    onClick={() => handleCancelAttend(s)}
                  >
                    참석 취소
                  </button>
                )}
              </div>
              {openScheduleId === s.scheduleId && (
                <div className="attendee-list">
                  {s.attendeeNicknames.length === 0
                    ? "아직 참석한 사람이 없어요"
                    : s.attendeeNicknames.join(", ")}
                </div>
              )}
            </div>
          ))}

          <h2 className="section-title">멤버 {club.members.length}명</h2>
          <div className="card card-left">
            {club.members.map((m) => (
              <div key={m.memberId} className="member-row">
                <span>{m.nickname}</span>
                {m.role === "LEADER" && <span className="badge">모임장</span>}
              </div>
            ))}
          </div>
        </>
      )}

      {/* [추가]2026.12.27권성애 아래 탭 바 */}
      <TabBar />
    </main>
  );
}
