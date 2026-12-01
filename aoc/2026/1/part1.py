# Quick python impl to check my Lisp answer
f = open('input.txt')

counts = {}

for line in f:
    line = line.strip()
    num = int(line)

    if num in counts:
        counts[num] = counts[num] + 1
    else:
        counts[num] = 1


sorted_counts = dict(sorted(counts.items(), key=lambda item: item[1]))
print(sorted_counts)



