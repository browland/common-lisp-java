(defun turn (startPos steps direction)
  (let ((newPos 0))
    (setq newPos
      (if (eq direction :cw)
        (mod (+ startPos steps) 100)
        (mod (- startPos steps) 100)))
    newPos))

;; direction nor startPos matter
(defun rotations (steps)
  (floor (/ steps 100)))

; fiddly impl until we implement 'cond'
(defun zeroCrossing (start residue direction)
  (if (eq direction :cw)
    (if (< residue start)
        (if (eq start 0) nil t)
        (if (eq residue 0)
            (if (eq start 0) nil t)
            nil))
    (if (> residue start)
        (if (eq start 0) nil t)
        (if (eq residue 0)
            (if (eq start 0) nil t)
            nil))))

(defun countZeroCrossings (start steps direction)
  (let ((residue (turn start steps direction))
        (fullTurns (rotations steps)))
    (let ((residualZeroCrossing (zeroCrossing start residue direction)))
      (if residualZeroCrossing (incf fullTurns))
      fullTurns)))

(defun test (start steps dir expectedEnd expectedZeroes)
  (let ((zeroes (countZeroCrossings start steps dir))
        (newPos (turn start steps dir)))
    (if (eq expectedEnd newPos)
      (if (eq expectedZeroes zeroes)
        (format t "OK")
        (format t "FAIL: expected zeroes ~S, actual ~S" expectedZeroes zeroes))
      (format t "FAIL: expected end: ~S, actual ~S" expectedEnd newPos))))

;     start steps dir  expectedEnd expectedZeroes
(test 99    1     :cw  0           1)
(test 98    2     :cw  0           1)
(test 0     99    :cw  99          0)
(test 99    2     :cw  1           1)
(test 1     2     :acw 99          1)
(test 0     100   :acw 0           1)
(test 0     100   :cw  0           1)
(test 0     200   :cw  0           2)
(test 0     200   :acw 0           2)
(test 99    201   :cw  0           3)
(test 1     201   :acw 0           3)

; tests against test.txt
;     start steps dir  expectedEnd expectedZeroes
(test 50    68    :acw 82          1)
(test 82    30    :acw 52          0)
(test 52    48    :cw  0           1)
(test 0     5     :acw 95          0)