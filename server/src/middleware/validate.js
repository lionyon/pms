const { ValidationError } = require('../utils/errors');
const { ZodError } = require('zod');

function validate(schema, source = 'body') {
  return (req, res, next) => {
    try {
      const data = schema.parse(req[source]);
      req[source] = data;
      next();
    } catch (err) {
      if (err instanceof ZodError) {
        const messages = err.errors.map(e => `${e.path.join('.')}: ${e.message}`).join('; ');
        return next(new ValidationError(messages));
      }
      return next(err);
    }
  };
}

module.exports = { validate };