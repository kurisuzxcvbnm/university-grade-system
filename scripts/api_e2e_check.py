# -*- coding: utf-8 -*-
"""端到端接口检查脚本：可在本地（直连 8080）或 Docker/Nginx 后（http://localhost/api）运行。

用法：
    python scripts/api_e2e_check.py [BASE_URL]     # 默认 http://localhost:8080/api
"""
import json
import sys
import urllib.error
import urllib.request

BASE = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080/api").rstrip("/")


def call(path, method="GET", token=None, body=None):
    req = urllib.request.Request(BASE + path, method=method)
    if token:
        req.add_header("Authorization", "Bearer " + token)
    if body is not None:
        req.add_header("Content-Type", "application/json")
        req.data = json.dumps(body).encode()
    try:
        with urllib.request.urlopen(req, timeout=20) as r:
            return r.status, json.loads(r.read().decode())
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read().decode())


def login(username):
    st, d = call("/auth/login", "POST", body={"username": username, "password": "123456"})
    assert st == 200 and d["code"] == 200, (username, st, d)
    return d["data"]["token"], d["data"]["user"]


def main():
    ta, ua = login("admin")
    tt, ut = login("T2026001")
    ts, us = login("2023010101")
    print("LOGIN OK:", ua["role"], ua["realName"], "|", ut["role"], ut["realName"],
          "|", us["studentNo"], us["className"])

    _, my_tcs = call("/academic/teaching-class", token=tt)
    my_tc_id = my_tcs["data"][0]["id"]

    checks = [
        ("dashboard admin", ta, "/dashboard"),
        ("dashboard teacher", tt, "/dashboard"),
        ("dashboard student", ts, "/dashboard"),
        ("meta", ta, "/meta"),
        ("grades admin", ta, "/grades?page=1&size=5"),
        ("grades teacher", tt, "/grades?page=1&size=5"),
        ("grades student", ts, "/grades?page=1&size=5"),
        ("statistics overview", ta, "/statistics/overview"),
        ("statistics teacher", tt, f"/statistics/teacher/{my_tc_id}"),
        ("transcript student", ts, "/statistics/transcript"),
        ("transcript admin", ta, "/statistics/transcript?studentId=1"),
        ("appeals admin", ta, "/appeals"),
        ("appeals teacher", tt, "/appeals"),
        ("appeals student", ts, "/appeals"),
        ("enrollments", ta, "/enrollments?page=1&size=5"),
        ("academic students", ta, "/academic/student?page=1&size=3"),
        ("academic teaching-class", tt, "/academic/teaching-class"),
        ("logs", ta, "/logs?limit=5"),
    ]
    for name, tok, path in checks:
        st, d = call(path, token=tok)
        ok = st == 200 and d.get("code") == 200
        print(("OK  " if ok else "FAIL"), name, "->", str(d.get("message")), "" if ok else str(d)[:220])
        assert ok, (name, d)

    # 业务闭环：教师录入 -> 提交 -> 管理员复核 -> 越权拦截 -> 学生申诉
    _, draft = call("/grades?status=%E8%8D%89%E7%A8%BF&size=1", token=tt)
    g0 = draft["data"]["list"][0]
    payload = {
        "teachingClassId": g0["teaching_class_id"], "studentId": g0["student_id"],
        "regularScore": 92, "midtermScore": 88, "finalScore": 90, "labScore": 85,
        "remark": "API测试"
    }
    st, r = call("/grades", "POST", tt, payload)
    print("SAVE GRADE:", st, r.get("code"), r.get("data", {}).get("total_score") if r.get("data") else r.get("message"))
    assert r["code"] == 200
    gid = r["data"]["id"]

    st, r = call("/grades/submit", "POST", tt, {"ids": [gid]})
    print("SUBMIT:", st, r.get("code"), r.get("data"))
    assert r["code"] == 200

    st, r = call("/grades/review", "POST", ta, {"ids": [gid], "action": "通过"})
    print("REVIEW:", st, r.get("code"), r.get("data"))
    assert r["code"] == 200

    st, r = call("/grades/review", "POST", ts, {"ids": [gid], "action": "通过"})
    print("STUDENT REVIEW BLOCKED:", st, r.get("code"), r.get("message"))
    assert r["code"] == 403

    t_owner, _ = login(g0["student_no"])
    st, r = call("/appeals", "POST", t_owner, {"gradeId": gid, "reason": "测试复核流程"})
    print("APPEAL by owner:", st, r.get("code"), r.get("message"))
    assert r["code"] == 200

    print("ALL_API_TESTS_PASSED")


if __name__ == "__main__":
    main()
