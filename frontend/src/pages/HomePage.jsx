// =====================================================================
// HomePage.jsx : 03 홈 (주소 /, 날짜를 고르면 /?date=2026-12-29)
// [추가]2026.12.26권성애 12번 하루 할 일
//   GET    /api/home?date=            — 그날 할 일 + 진행률 + 한 주 점 + 내일 모임
//   PATCH  /api/daily-task/{id}/done  — 체크 · 체크 해제 (오늘만)
//   DELETE /api/daily-task/{id}       — 삭제 (지난 날 제외)
//
//   맨 위 한 주 7칸: 기본은 오늘, 날짜를 누르면 그날 할 일, ‹ › 로 주 이동 (지난주도 볼 수 있음)
//   날짜 규칙: 지난 날 = 보기만 / 오늘 = 체크 · 추가 · 삭제 / 내일 이후 = 추가 · 삭제 (체크 칸 흐리게)
//   할 일 옆 모임은 "모임 · 이름" 배지 (개인 할 일과 헷갈리지 않게, 긴 이름은 … 로 자름)
//   [추가]2026.12.26권성애 삭제 = 소프트 삭제 → 5초 동안 "지웠어요 · 되돌리기" 안내 (POST /api/daily-task/{id}/restore)
//   [추가]2026.12.27권성애 13번 "오늘 돌아보기" 카드 (그날 돌아보기 · 쓰러 가기) + 아래 탭 바 (홈 · 모임 · 기록)
//   pushCard : App.jsx 가 만든 "이 기기 알림" 칸 (화면 12 내 정보를 만들 때까지 맨 아래에 작게)
// =====================================================================
import { useEffect, useState } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import {
  TIME_SLOTS,
  dateLabel,
  timeLabel,
  toDateValue,
  fromDateValue,
  weekLabelOf,
  getThisMonday,
} from "../clubLabel.js";
// [추가]2026.12.27권성애 13번 기분 글자 · 아래 탭 바
import { moodLabel } from "../clubLabel.js";
import TabBar from "../TabBar.jsx";

export default function HomePage({ member, pushCard, onLogout }) {
  const navigate = useNavigate();
  const location = useLocation();
  const todayValue = toDateValue(new Date());

  // 고른 날짜: 주소의 ?date= (할 일 추가에서 돌아올 때) → 없으면 오늘
  const queryDate = new URLSearchParams(location.search).get("date");
  const [selectedDate, setSelectedDate] = useState(queryDate || todayValue);
  const [home, setHome] = useState(null);
  const [message, setMessage] = useState("");
  // [추가]2026.12.26권성애 방금 지운 할 일 (되돌리기 안내, 없으면 null)
  const [deletedTask, setDeletedTask] = useState(null);

  useEffect(() => {
    loadHome(selectedDate);
  }, [selectedDate]);

  async function loadHome(date) {
    const resp = await fetch("/api/home?date=" + date);
    if (!resp.ok) {
      setMessage("홈을 불러오지 못했어요 (" + resp.status + ")");
      return;
    }
    setHome(await resp.json());
  }

  // 오류 글자는 3초 뒤 자동으로 지움 (10번 일정 칸과 같은 방식)
  useEffect(() => {
    if (message === "") {
      return;
    }
    const timer = setTimeout(() => setMessage(""), 3000);
    return () => clearTimeout(timer);
  }, [message]);

  // [추가]2026.12.26권성애 되돌리기 안내는 5초 뒤 자동으로 사라짐
  useEffect(() => {
    if (deletedTask === null) {
      return;
    }
    const timer = setTimeout(() => setDeletedTask(null), 5000);
    return () => clearTimeout(timer);
  }, [deletedTask]);

  // 날짜 고르기 → 주소에도 남겨 둠 (새로고침해도 그 날짜)
  function selectDate(value) {
    setSelectedDate(value);
    navigate("/?date=" + value, { replace: true });
  }

  // ‹ › : 고른 날짜를 7일 앞 · 뒤로 (요일은 그대로)
  function moveWeek(days) {
    const date = fromDateValue(selectedDate);
    date.setDate(date.getDate() + days);
    selectDate(toDateValue(date));
  }

  async function handleToggleDone(task) {
    const resp = await fetch("/api/daily-task/" + task.taskId + "/done", {
      method: "PATCH",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ done: !task.done }),
    });
    if (resp.status === 404) {
      window.alert("이미 지워진 할 일이에요");
    } else if (!resp.ok) {
      setMessage("바꾸지 못했어요 (" + resp.status + ")");
    }
    loadHome(selectedDate);
  }

  async function handleDeleteTask(task) {
    if (!window.confirm('"' + task.title + '" 할 일을 지울까요?')) {
      return;
    }
    const resp = await fetch("/api/daily-task/" + task.taskId, {
      method: "DELETE",
    });
    if (resp.status === 404) {
      window.alert("이미 지워진 할 일이에요");
    } else if (!resp.ok) {
      setMessage("지우지 못했어요 (" + resp.status + ")");
    } else {
      // [추가]2026.12.26권성애 지운 뒤 "지웠어요 · 되돌리기" 안내
      setDeletedTask(task);
    }
    loadHome(selectedDate);
  }

  // [추가]2026.12.26권성애 되돌리기 — 지운 시각을 비워서 다시 보이게
  async function handleUndoDelete() {
    const task = deletedTask;
    setDeletedTask(null);
    const resp = await fetch("/api/daily-task/" + task.taskId + "/restore", {
      method: "POST",
    });
    if (!resp.ok) {
      setMessage("되돌리지 못했어요 (" + resp.status + ")");
    }
    loadHome(selectedDate);
  }

  // 고른 날짜가 들어 있는 주의 7일 (월 ~ 일)
  const monday = getThisMonday(fromDateValue(selectedDate));
  const weekDays = [];
  for (let i = 0; i < 7; i++) {
    const day = new Date(monday);
    day.setDate(monday.getDate() + i);
    weekDays.push(day);
  }
  const firstMonth = weekDays[0].getMonth() + 1;
  const lastMonth = weekDays[6].getMonth() + 1;
  const monthText =
    firstMonth === lastMonth
      ? firstMonth + "월"
      : firstMonth + "월 ~ " + lastMonth + "월";

  // 'YYYY-MM-DD' 글자는 크기 비교 = 날짜 비교
  const isPast = selectedDate < todayValue;
  const isToday = selectedDate === todayValue;
  const isFuture = selectedDate > todayValue;
  // [추가]2026.12.27권성애 돌아보기는 오늘 · 어제만 쓰고 고침 (서버와 같은 규칙)
  const yesterday = new Date();
  yesterday.setDate(yesterday.getDate() - 1);
  const canWriteReview = isToday || selectedDate === toDateValue(yesterday);

  return (
    // [추가]2026.12.27권성애 page-tab = 아래 탭 바에 내용이 가리지 않게 아래 여백
    <main className="page page-left page-tab">
      {/* 날짜 제목 줄: 월 · 닉네임 + ‹ › */}
      <div className="week-head">
        <span className="field-label week-month">
          {monthText} · {member.nickname}님
        </span>
        <button
          type="button"
          className="week-move"
          onClick={() => moveWeek(-7)}
        >
          ‹
        </button>
        <button type="button" className="week-move" onClick={() => moveWeek(7)}>
          ›
        </button>
      </div>

      {/* 한 주 7칸 — 지난 날은 흐린 글자(누를 수는 있음), 점 = 할 일이 있는 날 */}
      <div className="week-row">
        {weekDays.map((day) => {
          const value = toDateValue(day);
          const hasTask = home && home.taskDates.includes(value);
          let className = "week-day";
          if (value === selectedDate) {
            className += " week-day-selected";
          } else if (value < todayValue) {
            className += " week-day-past";
          }
          return (
            <button
              type="button"
              key={value}
              className={className}
              onClick={() => selectDate(value)}
            >
              <span className="week-day-name">{weekLabelOf(day)}</span>
              <span className="week-day-number">
                {day.getDate() === 1
                  ? day.getMonth() + 1 + "/1"
                  : day.getDate()}
              </span>
              <span
                className={hasTask ? "week-dot" : "week-dot week-dot-empty"}
              ></span>
            </button>
          );
        })}
      </div>

      {message && <p className="error">{message}</p>}

      {home && (
        <>
          {/* 그날 할 일 카드 */}
          <div className="card card-left task-card">
            <div className="task-card-head">
              <span className="task-card-title">{dateLabel(selectedDate)}</span>
              <span className="task-card-count">
                {isFuture
                  ? "할 일 " + home.totalCount + "개"
                  : home.doneCount + " / " + home.totalCount + " 완료"}
              </span>
            </div>
            {/* 진행률 막대 (미래는 체크가 없으니 숨김) */}
            {!isFuture && home.totalCount > 0 && (
              <div className="progress-bar">
                <div
                  className="progress-fill"
                  style={{
                    width:
                      Math.round((home.doneCount / home.totalCount) * 100) +
                      "%",
                  }}
                ></div>
              </div>
            )}

            {isFuture && (
              <p className="notice notice-small">
                미리 적어 둔 할 일이에요. 체크는 그날 할 수 있어요
              </p>
            )}
            {isPast && (
              <p className="notice notice-small">
                지난 날은 보기만 할 수 있어요
              </p>
            )}

            {home.totalCount === 0 && (
              <p className="empty-text">
                {isPast ? "이날은 할 일이 없었어요" : "아직 할 일이 없어요"}
              </p>
            )}

            {/* 시간대별로 묶어서 (아침 → 점심 → 저녁 → 하루 종일), 서버가 이미 정렬해 줌 */}
            {TIME_SLOTS.map((slot) => {
              const slotTasks = home.tasks.filter(
                (t) => t.timeSlot === slot.value,
              );
              if (slotTasks.length === 0) {
                return null;
              }
              return (
                <div key={slot.value}>
                  <div className="slot-label">{slot.label}</div>
                  {slotTasks.map((task) => (
                    <div key={task.taskId} className="task-row">
                      {/* 체크 칸 — 오늘만 누를 수 있음 */}
                      <button
                        type="button"
                        className={
                          task.done ? "task-check task-check-on" : "task-check"
                        }
                        disabled={!isToday}
                        aria-label={task.done ? "체크 해제" : "체크"}
                        onClick={() => handleToggleDone(task)}
                      >
                        {task.done ? "✓" : ""}
                      </button>
                      <span
                        className={
                          task.done
                            ? "task-title task-title-done"
                            : "task-title"
                        }
                      >
                        {task.title}
                      </span>
                      {/* 모임과 연결한 할 일 — "모임 · 이름" */}
                      {task.clubName && (
                        <span className="club-badge">
                          모임 · {task.clubName}
                        </span>
                      )}
                      {/* 삭제 — 지난 날은 없음 */}
                      {!isPast && (
                        <button
                          type="button"
                          className="task-delete"
                          onClick={() => handleDeleteTask(task)}
                        >
                          삭제
                        </button>
                      )}
                    </div>
                  ))}
                </div>
              );
            })}

            {/* 할 일 추가 — 지난 날은 없음, 고른 날짜를 넘김 */}
            {!isPast && (
              <Link
                to={"/task/new?date=" + selectedDate}
                className="button notice-button"
              >
                + 할 일 추가
              </Link>
            )}
          </div>

          {/* [추가]2026.12.27권성애 돌아보기 카드 — 미래는 없음 */}
          {!isFuture && (
            <div className="card card-left review-card">
              {/* [추가]2026.12.27권성애 제목 오른쪽에 쓸 수 있는 기간 안내 (쓸 수 있는 날에만) */}
              <div className="task-card-head">
                <span className="task-card-title">
                  {isToday ? "오늘 돌아보기" : "이날 돌아보기"}
                </span>
                {canWriteReview && (
                  <span className="task-card-count">
                    오늘 · 어제만 쓰고 고칠 수 있어요
                  </span>
                )}
              </div>
              {home.reviewMood && (
                <p className="record-review">
                  <b>{moodLabel(home.reviewMood)}</b>
                  {home.reviewMemo && " · " + home.reviewMemo}
                </p>
              )}
              {/* [추가]2026.12.27권성애 안 쓴 날은 "아직 안 썼어요" 대신 그 자리에 바로 "돌아보기 쓰기 ›" */}
              {canWriteReview && (
                <Link
                  to={"/review?date=" + selectedDate}
                  className="record-link"
                >
                  {home.reviewMood ? "고치기 ›" : "돌아보기 쓰기 ›"}
                </Link>
              )}
              {!home.reviewMood && !canWriteReview && (
                <p className="empty-text">이날은 돌아보기가 없어요</p>
              )}
            </div>
          )}

          {/* 내일 모임 (홈 날짜와 상관없이 늘 내일) */}
          <div className="card card-left">
            <div className="task-card-title">내일 모임</div>
            {home.tomorrowSchedules.length === 0 && (
              <p className="empty-text">내일은 모임 일정이 없어요</p>
            )}
            {home.tomorrowSchedules.map((s) => (
              <Link
                key={s.scheduleId}
                to={"/club/" + s.clubId}
                className="tomorrow-item"
              >
                <b>{s.clubName}</b> · {dateLabel(s.scheduleDate)}{" "}
                {timeLabel(s.startTime)} · {s.place}
              </Link>
            ))}
          </div>
        </>
      )}

      {/* [추가]2026.12.27권성애 "내 모임" 버튼은 아래 탭 바의 "모임"으로 옮김 */}

      {/* 이 기기 알림 칸 (App.jsx 에서 받음) */}
      {pushCard}

      <button className="button button-text" onClick={onLogout}>
        로그아웃
      </button>

      {/* [추가]2026.12.27권성애 아래 탭 바 */}
      <TabBar />

      {/* [추가]2026.12.26권성애 지운 뒤 5초 동안 화면 아래에 뜨는 안내 */}
      {deletedTask && (
        <div className="undo-toast" role="status">
          {/* 받침에 따라 을/를이 달라져서 "할 일을"로 고정 */}
          <span className="undo-toast-text">
            「{deletedTask.title}」 할 일을 지웠어요
          </span>
          <button
            type="button"
            className="undo-toast-button"
            onClick={handleUndoDelete}
          >
            되돌리기
          </button>
        </div>
      )}
    </main>
  );
}
